from pathlib import Path
import subprocess,shutil,json,hashlib,tempfile,argparse
project=Path(__file__).resolve().parents[1]
parser=argparse.ArgumentParser(description='Kiểm tra các luồng console trên bản sao dữ liệu.')
parser.add_argument('--classes',default=str(project/'out-test'),help='Thư mục chứa class đã biên dịch')
args=parser.parse_args()
cp=Path(args.classes).resolve()
cases=Path(tempfile.mkdtemp(prefix='oop-console-'))
checks=[]
def run(name,lines):
 root=cases/name
 shutil.copytree(project/'data',root/'data',dirs_exist_ok=True)
 r=subprocess.run(['java','-cp',str(cp),'tracnghiem.Main'],cwd=root,input='\n'.join(lines)+'\n',text=True,capture_output=True,timeout=30)
 (root/'console.txt').write_text(r.stdout+r.stderr,encoding='utf-8')
 assert r.returncode==0 and 'Đã xảy ra lỗi:' not in r.stdout and 'Exception in thread' not in r.stderr,(name,r.stdout[-2000:],r.stderr)
 return root,r.stdout

def check(name,ok):
 assert ok,name
 checks.append(name)
 print('PASS',name,flush=True)

def rows(root,name):
 return [s.split('|') for s in (root/'data'/name).read_text(encoding='utf-8').splitlines() if s and not s.startswith('#')]

root,out=run('all_menus',['1','1','0','2','1','0','3','1','0','4','1','0','5','1','0','7','1','2','3','4','5','10','6','7','8','9','TS003','10','0','8','1','3','0','0'])
check('all list menus and all 10 statistics functions', '50 môn học, 60 người dùng, 80 câu hỏi, 50 đề thi, 150 kết quả.' in out and (root/'data/baocao_thongke.txt').stat().st_size>1000)
root,out=run('subject_crud',['1','2','MH_TEST','Môn kiểm thử','3','3','MH_TEST','Tên đã sửa','4','5','2','ten da sua','4','MH_TEST','y','0','0'])
check('subject CRUD/search',not any(r[1]=='MH_TEST' for r in rows(root,'monhoc.txt')) and out.count('ghi file thành công')==3)
root,out=run('student_crud',['2','2','1','TS_TEST','Người kiểm thử','01/01/2005','test@example.com','CNTT01','3','TS_TEST','','','','CNTT02','5','2','nguoi kiem thu','4','TS_TEST','y','0','0'])
check('student CRUD/search',not any(r[1]=='TS_TEST' for r in rows(root,'nguoidung.txt')) and out.count('ghi file thành công')==3)
root,out=run('teacher_crud',['2','2','2','GV_TEST','Giáo viên thử','01/01/1990','teacher@example.com','Java','3','GV_TEST','','','','OOP','5','3','2','4','GV_TEST','y','0','0'])
check('teacher CRUD/search',not any(r[1]=='GV_TEST' for r in rows(root,'nguoidung.txt')) and out.count('ghi file thành công')==3)
root,out=run('question_crud',['3','2','1','CH_TEST','Câu hỏi kiểm thử','MH001','1','2','Lựa chọn A','Lựa chọn B','A','3','CH_TEST','Nội dung đã sửa','','','n','5','2','noi dung da sua','4','CH_TEST','y','0','0'])
check('question CRUD/search',not any(r[1]=='CH_TEST' for r in rows(root,'cauhoi.txt')) and out.count('ghi file thành công')==3)
root,out=run('other_question_types',['3','2','2','CH_MULTI','Chọn nhiều','MH001','1','3','Đúng A','Sai B','Đúng C','A,C','2','3','CH_BOOL','Câu đúng sai','MH001','2','D','1','0','0'])
check('create multiple-answer and true-false through menus',any(r[1]=='CH_MULTI' and r[5]=='AC' for r in rows(root,'cauhoi.txt')) and any(r[1]=='CH_BOOL' and r[5]=='D' for r in rows(root,'cauhoi.txt')))
root,out=run('exam_crud',['4','2','DT_TEST','Đề kiểm thử','MH001','1','CH001,CH002,CH001','3','DT_TEST','Đề đã sửa','','2','n','5','2','de da sua','4','DT_TEST','y','0','0'])
check('exam CRUD/search',not any(r[1]=='DT_TEST' for r in rows(root,'dethi.txt')) and out.count('ghi file thành công')==3)
root,out=run('result_crud',['5','2','KQ_TEST','TS001','DT002','5','10','01/10/2026','3','KQ_TEST','','','','5','4','9','10','4','KQ_TEST','y','0','0'])
check('manual result CRUD/search retains snapshot',not any(r[1]=='KQ_TEST' for r in rows(root,'ketqua.txt')) and out.count('ghi file thành công')==3)
root,out=run('perfect_exam_and_review',['6','GV001','TS001','DT002','y','X','C','B','A,C','D','A','5','6','KQ151','0','0'])
r=rows(root,'ketqua.txt')[-1]
check('exam validation, full score and review persisted detail',r[1]=='KQ151' and float(r[4])==10 and r[5:7]==['5','5'] and len(r)==14 and bool(r[12]) and 'Lúc thi:' in out)
root,out=run('partial_exam',['6','TS001','DT002','y','C','B','A','D','A','0'])
r=rows(root,'ketqua.txt')[-1]
check('partial scoring remains 9 points and 4/5 fully correct',float(r[4])==9 and r[5:7]==['4','5'] and len(r)==14)
root,out=run('skipped_exam',['6','TS001','DT002','y','','','','','','0'])
r=rows(root,'ketqua.txt')[-1]
check('skipped answers save 0 with full snapshots',float(r[4])==0 and r[5:7]==['0','5'] and r[12])
root,out=run('eof_exam',['6','TS001','DT002','y','C'])
r=rows(root,'ketqua.txt')[-1]
check('EOF during exam submits completed answers',float(r[4])==2 and r[5:7]==['1','5'] and 'Tự động nộp' in out)
root,out=run('blocked_history_edits',['2','4','TS050','0','4','3','DT001','4','DT050','0','3','3','CH001','4','CH001','0','1','4','MH001','0','0'])
check('block related deletions and historical edits without dangling references',len(rows(root,'nguoidung.txt'))==60 and len(rows(root,'dethi.txt'))==50 and len(rows(root,'cauhoi.txt'))==80 and len(rows(root,'monhoc.txt'))==50 and 'hãy tạo đề mới' in out)
root,out=run('cancel_delete',['1','4','MH050','n','0','0'])
check('cancel independent deletion',len(rows(root,'monhoc.txt'))==50 and 'Đã hủy xóa' in out)
root,out=run('current_class_changes',['2','3','TS001','','','','LOP_MOI','0','7','9','TS001','0','0'])
check('historical class survives current class edit',next(r for r in rows(root,'nguoidung.txt') if r[1]=='TS001')[5]=='LOP_MOI' and all(r[11]=='CNTT01' for r in rows(root,'ketqua.txt') if r[2]=='TS001') and 'Lớp lúc thi: CNTT01' in out)
(cases/'console-results.json').write_text(json.dumps({'passed':len(checks),'checks':checks},ensure_ascii=False,indent=2),encoding='utf-8')
print('ALL PASS:',len(checks),'console scenarios')
