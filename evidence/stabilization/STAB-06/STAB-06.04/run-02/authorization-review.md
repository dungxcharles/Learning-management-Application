# GATE-STAB-06-04 — Đối chiếu thiết kế authorization và bàn giao

Nguồn: SpecSTAB §6/7.3, AC-NOTI-01..06; API/ERD mục06.02 đã duyệt. **Đây là review hợp đồng**, không chứng nhận endpoint/producer đã chạy. Runtime chưa có module Notifications, schema không thay guard hiện hành.

| Mục đối chiếu | Hợp đồng đã ghi và kết quả review | Nơi kiểm runtime còn lại |
|---|---|---|
| Người nhận | Lấy user từ JWT server, chỉStudent đúngmembership/EligibilityPolicy; điểm chỉownerSubmission. Không nhận recipientId do client chọn. Đạt thiết kế. | 10/12, TC01/02/07/08/11/12 |
| List | LuônWHERErecipient_id=currentUser, cursorkhôngđổiaccount; Teacher200empty/0unread. Đạt thiết kế; SQLharness chỉthửpatternlọc, khôngendpoint. | 10/11/12, TC08/11/12/13 |
| Mark-read | Chỉowner,401chưalogin/403ngườikhác; COALESCEreadAtserver/idempotent, mộtmục. Đạt thiết kế;DBkhôngtựngăncậpnhậtngườikhácnếuservicebỏfilter. | 10/11/12, TC09/12 |
| Target | Recheckclass/resource/membership/eligibility/ownSubmission hiệnhành; APIfilekiểmquyềnlại sauresolve. Đạt thiết kế. | 10/11/12, TC08/10/12 |
| Xóa/mấtquyền | GiữhistorygenericContentunavailable, ẩnclass/title/score/target;404/403khôngròmetadata. SQLharness chỉchứngminhhistorykhôngchặnxóa,khôngchứngminhredaction. | 10/11/12, TC10 |
| Account/cache | DọnJWT/cachevàresponsecũkhi401/logout/đổiaccount;403khônglogoutnhầm. Đạt thiết kế, phảikiểmtrênUI thật. | 11/12, TC09/12/13 |
| Recipient snapshot | Class-first lock, giờsaukhóa, joinedAt<=event, khôngfan-outlạikhi replay; cutoffsốngquakhởilại. Đạt thiết kế;harnessunique khôngchứngminhbusinessracejoin/leave/Publish. | 10/12, TC05/06/07 |
| Transaction/điểm | Business/revision/event/recipient cùngtransaction;null→0→8→0táchversion;feedback-only/cùngđiểmkhôngevent. Đạt thiết kế, SQLharness khôngthayproducer nghiệpvụ. | 10/12, TC03/04/05/06 |

## Từng TC cần bàn giao

| TC-STAB-NOTI | Phần được06.04 đối chứng | Phần chưa được nghiệm thu |
|---|---|---|
|01|Constraint identity/event-recipient trênfixtureSQL|Uploadthật,recipientđúngquyền,unread/F5 |
|02|PublishtransactionrollbackSQL,typedtargetconstraint|Draft/Publishlỗi/thànhcông quaAPIthật |
|03|SQLgrade0→8→0/revisionvàhai eventcùngscore/time|Gradeproducerthật,guardfile/deadline/pending/stale |
|04|Samescorefilter/feedbackpatternkhôngevent;CHECKchặnUPDATEDcùngđiểm|Requestnghiệpvụthật vàmọitrườnghợplỗi |
|05|RollbackSQL,uniquePK/businessidentity/event-recipient và2connectiontrùngidentity|ReplayproducerHTTP/nghiệpvụ,snapshotmembershiprace |
|06|Cutoffwriteonce/restart/SQL-initreapplykhôngreset;legacyUPDATEDrevision1đượclưu|Bậttínhnăng10khôngbackfill,sửabàicũquaAPIthật |
|07|ReviewcontractjoinedAt<=event,class-first/timepoint|Join/Publishđồngthờivàbiênthờigianbusiness |
|08|SQLrecipientfiltervàownsourcefixture|TáchđiểmStudent/lớpBthật,khônglộpayload |
|09|COALESCEreadAtmộtmục/idempotent,persistsquaapp/DBrestart|Click/F5/logout-login/đổiaccounttrênUI |
|10|Xóaclass/resourcegiữevent/recipient,khôngFKcảnxóa|Resolveđúngitem,redactkhi404/403vàfileguard |
|11|ReviewTeacherempty/noTeacherproducers|TrangTeacherempty,khôngeventjoin/submit/replace/self |
|12|Reviewowner/401/403vàpatternlọcSQL|Endpoints thậtchặnIDngườikhác vàbodyrecipientIdgiả |
|13|ReviewLoading/Error/RetrykhácEmpty vàcachecũ|UIchậm/mấtmạng/Retryđúng,khôngmock |

Không đánh dấuDATA-02 toànluồng hoặc6ACNotificationsĐạt từharness này. GATE06-04 chỉđạt khiSQL/constraint/persistence thực vàđủảnh/log/Word/bàn giao. Những kiểmauthorization runtime ở10/11/12 vẫnChưachạy.
