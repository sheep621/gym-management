import { mkdir, writeFile } from 'node:fs/promises'

const hash = '$2a$10$/JlBkf0bpr2pD55wvnFX5u6ZQmiuePqd4mC2RMYDMmW/q1cRjqKA2'
const esc = (value) => `'${String(value).replaceAll("'", "''")}'`
const dateExpr = (offset) => offset >= 0
  ? `DATE_ADD(CURRENT_DATE, INTERVAL ${offset} DAY)`
  : `DATE_SUB(CURRENT_DATE, INTERVAL ${Math.abs(offset)} DAY)`
const dateTimeExpr = (offset, hour) => `DATE_ADD(${dateExpr(offset)}, INTERVAL ${hour} HOUR)`

const sql = []
sql.push('-- 健身房会员管理系统演示数据（可重复执行；仅用于开发/演示环境）')
sql.push('SET NAMES utf8mb4;')
sql.push('SET FOREIGN_KEY_CHECKS = 0;')

sql.push('INSERT IGNORE INTO sys_user (id, username, password_hash, role, status) VALUES')
const users = [[1, 'admin', 'ADMIN'], ...Array.from({ length: 80 }, (_, i) => [i + 2, `member${String(i + 1).padStart(3, '0')}`, 'MEMBER']), ...Array.from({ length: 10 }, (_, i) => [i + 82, `coach${String(i + 1).padStart(2, '0')}`, 'COACH'])]
sql.push(users.map(([id, username, role]) => `(${id}, ${esc(username)}, ${esc(hash)}, ${esc(role)}, 'ACTIVE')`).join(',\n') + ';')

const surnames = ['张','李','王','赵','陈','刘','杨','黄','周','吴','徐','孙','胡','朱','高','林','何','郭','马','罗']
const given = ['子涵','浩然','欣怡','宇轩','雨桐','俊杰','思远','佳宁','梓轩','诗涵','明哲','若曦','嘉豪','梦琪','天佑','安然']
sql.push('INSERT IGNORE INTO member_profile (id, user_id, real_name, phone, gender, birthday, height, weight) VALUES')
sql.push(Array.from({ length: 80 }, (_, i) => {
  const name = surnames[i % surnames.length] + given[i % given.length]
  const gender = i % 3 === 0 ? 'FEMALE' : 'MALE'
  const phone = `138${String(10000000 + i * 7919).slice(0, 8)}`
  const birthday = `${1988 + (i % 12)}-${String((i % 12) + 1).padStart(2, '0')}-${String((i % 26) + 1).padStart(2, '0')}`
  const height = (158 + (i * 3) % 35).toFixed(2)
  const weight = (48 + (i * 7) % 38).toFixed(2)
  return `(${i + 1}, ${i + 2}, ${esc(name)}, ${esc(phone)}, '${gender}', '${birthday}', ${height}, ${weight})`
}).join(',\n') + ';')

sql.push('INSERT IGNORE INTO membership_card_type (id, name, price, duration_days, description, active) VALUES')
sql.push([
  `(1, '月卡', 299.00, 30, '适合短期体验，支持团体课程预约', 1)`,
  `(2, '季卡', 799.00, 90, '三个月畅练，含基础体测一次', 1)`,
  `(3, '半年卡', 1399.00, 180, '半年畅练，含体测和训练计划', 1)`,
  `(4, '年卡', 2399.00, 365, '全年畅练，含教练咨询服务', 1)`,
  `(5, '次卡', 499.00, 120, '有效期120天，可使用20次', 1)`,
].join(',\n') + ';')

sql.push('INSERT IGNORE INTO member_card (id, member_id, card_type_id, start_date, end_date, status) VALUES')
sql.push(Array.from({ length: 80 }, (_, i) => {
  const type = (i % 5) + 1
  const duration = [30, 90, 180, 365, 120][type - 1]
  const startOffset = -(i % 150)
  const status = i % 13 === 0 ? 'EXPIRED' : 'ACTIVE'
  return `(${i + 1}, ${i + 1}, ${type}, ${dateExpr(startOffset)}, DATE_ADD(${dateExpr(startOffset)}, INTERVAL ${duration} DAY), '${status}')`
}).join(',\n') + ';')

const specialties = ['力量训练','瑜伽普拉提','体能训练','动感单车','减脂塑形','功能康复','搏击训练','青少年体适能']
sql.push('INSERT IGNORE INTO coach_profile (id, user_id, real_name, phone, specialty, bio) VALUES')
sql.push(Array.from({ length: 10 }, (_, i) => `(${i + 1}, ${i + 82}, ${esc(['李教练','王教练','陈教练','赵教练','周教练','刘教练','孙教练','高教练','林教练','何教练'][i])}, ${esc(`139${String(20000000 + i * 19873).slice(0, 8)}`)}, ${esc(specialties[i % specialties.length])}, ${esc('国家认证健身教练，擅长制定循序渐进的训练计划')})`).join(',\n') + ';')

const courses = [
  ['基础瑜伽','瑜伽','改善柔韧性与身体控制，适合入门会员',60,20], ['动感单车','有氧','跟随音乐完成高效燃脂训练',45,25], ['核心塑形','塑形','强化核心肌群，改善体态与稳定性',50,18], ['力量入门','力量','学习自由重量和固定器械的安全使用',60,12], ['普拉提','普拉提','低冲击训练，提升核心力量和身体平衡',55,16], ['搏击操','有氧','结合拳击和有氧动作的团体训练',45,24], ['拉伸恢复','康复','针对训练后的肌肉放松与拉伸',40,20], ['HIIT燃脂','有氧','短时高强度间歇训练课程',35,18], ['背部舒展','康复','缓解久坐和训练带来的背部紧张',45,20], ['臀腿塑形','塑形','针对臀腿线条的力量与耐力训练',55,16], ['体能循环','体能','综合提升心肺、力量和敏捷性',60,15], ['青少年体适能','青少年','面向青少年的协调性和基础体能训练',50,12],
]
sql.push('INSERT IGNORE INTO course (id, name, category, description, duration_minutes, capacity, active) VALUES')
sql.push(courses.map((c, i) => `(${i + 1}, ${esc(c[0])}, ${esc(c[1])}, ${esc(c[2])}, ${c[3]}, ${c[4]}, 1)`).join(',\n') + ';')

sql.push('INSERT IGNORE INTO course_schedule (id, course_id, coach_id, start_at, end_at, location, capacity, status) VALUES')
sql.push(Array.from({ length: 60 }, (_, i) => {
  const offset = (i % 13) - 2
  const hour = [6, 9, 12, 14, 16, 19, 20][i % 7]
  const courseId = (i % 12) + 1
  const coachId = (i % 10) + 1
  const start = dateTimeExpr(offset, hour)
  const end = `DATE_ADD(${start}, INTERVAL ${courses[courseId - 1][3]} MINUTE)`
  return `(${i + 1}, ${courseId}, ${coachId}, ${start}, ${end}, ${esc(['一号团课室','二号团课室','力量区','瑜伽室'][i % 4])}, ${courses[courseId - 1][4]}, 'PUBLISHED')`
}).join(',\n') + ';')

sql.push('INSERT IGNORE INTO course_booking (id, schedule_id, member_id, status, booked_at, checked_in_at) VALUES')
sql.push(Array.from({ length: 240 }, (_, i) => {
  const scheduleId = Math.floor(i / 4) + 1
  const memberId = (i % 80) + 1
  const status = scheduleId <= 28 ? (i % 7 === 0 ? 'ABSENT' : 'ATTENDED') : (i % 9 === 0 ? 'CANCELLED' : 'BOOKED')
  const bookedAt = `DATE_SUB(CURRENT_TIMESTAMP, INTERVAL ${i % 20} DAY)`
  const checkedAt = status === 'ATTENDED' || status === 'ABSENT' ? `DATE_SUB(CURRENT_TIMESTAMP, INTERVAL ${i % 5} DAY)` : 'NULL'
  return `(${i + 1}, ${scheduleId}, ${memberId}, '${status}', ${bookedAt}, ${checkedAt})`
}).join(',\n') + ';')

const feedbackTexts = [
  '课程节奏安排合理，动作讲解清楚，对新手很友好。',
  '教练会及时纠正动作，希望下次增加课后拉伸时间。',
  '训练强度适中，完成后身体状态很好，会继续预约。',
  '课堂氛围很好，分组练习让动作更容易掌握。',
  '器械使用说明很详细，安全提示也比较到位。',
  '课程内容丰富，建议增加不同难度的替代动作。',
  '教练很有耐心，能够根据个人情况调整训练强度。',
  '整体体验不错，希望后续课程保持当前节奏。',
]
const replies = [
  '感谢你的认可，后续会继续做好动作分层指导。',
  '建议已收到，下节课会预留更充分的拉伸时间。',
  '感谢反馈，训练后也要注意补水和充分休息。',
  '很高兴课程对你有帮助，期待下次课堂见。',
]
const attendedBookingIds = Array.from({ length: 112 }, (_, i) => i + 1).filter(id => (id - 1) % 7 !== 0)
sql.push('INSERT IGNORE INTO course_feedback (id, booking_id, member_id, coach_id, rating, content, coach_reply, created_at, replied_at) VALUES')
sql.push(attendedBookingIds.slice(0, 80).map((bookingId, i) => {
  const scheduleId = Math.floor((bookingId - 1) / 4) + 1
  const memberId = ((bookingId - 1) % 80) + 1
  const coachId = ((scheduleId - 1) % 10) + 1
  const rating = i % 9 === 0 ? 3 : i % 3 === 0 ? 4 : 5
  const replied = i % 3 !== 0
  const createdAt = `DATE_SUB(CURRENT_TIMESTAMP, INTERVAL ${i % 18} DAY)`
  return `(${i + 1}, ${bookingId}, ${memberId}, ${coachId}, ${rating}, ${esc(feedbackTexts[i % feedbackTexts.length])}, ${replied ? esc(replies[i % replies.length]) : 'NULL'}, ${createdAt}, ${replied ? createdAt : 'NULL'})`
}).join(',\n') + ';')

sql.push('SET FOREIGN_KEY_CHECKS = 1;')
await mkdir(new URL('./', import.meta.url), { recursive: true })
await writeFile(new URL('./seed-demo.sql', import.meta.url), sql.join('\n\n') + '\n', 'utf8')
console.log('seed-demo.sql generated')
