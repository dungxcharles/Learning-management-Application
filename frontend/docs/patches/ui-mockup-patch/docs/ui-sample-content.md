# LearnClass UI — Nội dung mẫu cho lời chứng thực (Welcome)

Nguồn: [ui-spec.md](ui-spec.md) §6.1 `FE-WEL-07`, quyết định `FE-D-08`.

> **Toàn bộ nhân vật dưới đây là hư cấu** (nội dung mẫu cho prototype). Tên viết không dấu, không có trường học hay doanh nghiệp có thật. Phải thay bằng lời chứng thực thật hoặc gỡ khối này trước khi công khai sản phẩm.

Cách dùng: model chép nguyên bảng vào `src/constants/sampleTestimonials.js` dưới dạng mảng `{ id, group, name, role, place, quote }` (`group` là `'teacher'` hoặc `'student'`). Đầu file có comment `SAMPLE CONTENT: fictional people, replace before public release`. Hàng trên của marquee là nhóm Teacher (mục 1–12), hàng dưới là nhóm Student (mục 13–24). Không sửa chữ, không thêm mục.

Chữ cái đầu hiển thị trong vòng tròn lấy từ **chữ cái đầu của từ đầu tiên và từ cuối cùng** của tên (ví dụ `Nguyen Thi Lan` thành `NL`).

| # | Nhóm | Tên | Vai trò | Nơi | Lời trích |
|---|---|---|---|---|---|
| 1 | Teacher | Nguyen Thi Lan | Math teacher | Hanoi | I used to chase students for files over chat. Now they hand in assignments inside the class and I grade after the deadline. |
| 2 | Teacher | Tran Van Hung | Physics teacher | Hai Phong | Sharing a six-character code is all it takes. My students join instantly and everything is already waiting for them. |
| 3 | Teacher | Le Thu Ha | English teacher | Da Nang | Weekly vocabulary quizzes take me minutes to build, and scores appear the moment students submit. |
| 4 | Teacher | Pham Quoc Bao | Informatics teacher | Ho Chi Minh City | Shuffling questions and options cut down on copying. The timer and autosave keep every attempt fair. |
| 5 | Teacher | Vu Minh Chau | Literature teacher | Hue | I like giving a score and written feedback in one place. Students actually read the comments. |
| 6 | Teacher | Dang Huu Nghia | Chemistry teacher | Can Tho | All my review notes sit in the Documents tab. No more lost links in group chats. |
| 7 | Teacher | Bui Thanh Tam | Biology teacher | Nam Dinh | The progress page shows who has finished and who is behind, so I can check in with students early. |
| 8 | Teacher | Hoang Mai Anh | History teacher | Thai Binh | Extending a quiz deadline takes two clicks, and students who already submitted keep their results. |
| 9 | Teacher | Do Van Khoa | Programming instructor | Hanoi | Every student has a clear status: submitted, graded or missing. I always know where the class stands. |
| 10 | Teacher | Ngo Phuong Thao | Homeroom teacher | Hung Yen | Setting up a class took less than a minute, and there is no approval step for students. |
| 11 | Teacher | Ly Quang Vinh | Economics teacher | Da Nang | Average, highest and lowest scores for each quiz show me which topics need another lesson. |
| 12 | Teacher | Trinh Hai Yen | Math tutor | Hai Phong | Students can replace their file before the deadline, so I always receive the final version. |
| 13 | Student | Nguyen Minh Khoi | Grade 11 student | Hanoi | I see all my quizzes and deadlines on one class page. I stopped missing assignments. |
| 14 | Student | Tran Bao Ngoc | Grade 10 student | Ho Chi Minh City | The timer stays on screen and my answers save automatically, so I never worry about losing them. |
| 15 | Student | Le Gia Han | Grade 12 student | Da Nang | Joining a class only needs the code from my teacher. It took me about ten seconds. |
| 16 | Student | Pham Duc Anh | University freshman | Hanoi | I download slides and notes from the Documents tab whenever I revise. |
| 17 | Student | Vu Khanh Linh | Grade 11 student | Hue | I get my score and my teacher's feedback in the same place. It tells me exactly what to fix. |
| 18 | Student | Dang Quang Huy | Grade 10 student | Can Tho | After the deadline I can review which answers were right and wrong. That helps a lot before exams. |
| 19 | Student | Bui Ngoc Diep | Grade 12 student | Hai Phong | Uploading my assignment is simple, and I can swap the file if I spot a mistake before the deadline. |
| 20 | Student | Hoang Gia Bao | University freshman | Ho Chi Minh City | Everything for each subject is in one place: materials, quizzes and assignments. |
| 21 | Student | Do Thanh Truc | Grade 11 student | Nam Dinh | I like that the quiz warns me about unanswered questions before I submit. |
| 22 | Student | Ngo Tuan Kiet | Grade 10 student | Thai Binh | Status labels make it obvious what I still have to do: not started, in progress or submitted. |
| 23 | Student | Ly Hoai Thu | Grade 12 student | Hung Yen | My study group joined with one code and we all see the same deadlines. |
| 24 | Student | Trinh Minh Quan | University freshman | Da Nang | Clean and fast. I open the class, see what is due, and get on with it. |
