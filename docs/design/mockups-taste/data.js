// Dữ liệu mẫu, tự viết. due: số ngày tới hạn (≤ 0 là đến hạn), iv: khoảng cách hiện tại.
// st: chuỗi nhớ liên tiếp, last: mức nhớ lần cuối trong hôm nay.
const w = (text, ipa, pos, vi, en, ex, deck, p) => ({ text, ipa, pos, senses: [{ vi, en }], ex, decks: [deck], isNew: false, due: 0, iv: 1, ease: 2.5, st: 1, last: null, ...p });
const S = 'Từ trong sách', D = 'Đời sống', T = 'Du lịch';
const DECKS = [S, D, T];
const WORDS = [
  w('reluctant', '/rɪˈlʌktənt/', 'tính từ', 'miễn cưỡng', 'Not wanting to do something.', 'She was reluctant to lend him the money.', S, { due: -4, iv: 3, st: 2 }),
  w('narrow', '/ˈnærəʊ/', 'tính từ', 'hẹp', 'Small in width; not wide.', 'The street was too narrow for cars.', T, { due: -3, iv: 8, st: 3 }),
  w('gather', '/ˈɡæðə/', 'động từ', null, 'To bring things or people together in one place.', 'He gathered his notes and left.', S, { due: -2, iv: 3, st: 2, forms: ['gathered', 'gathers', 'gathering'] }),
  w('quiet', '/ˈkwaɪət/', 'tính từ', 'yên tĩnh', 'With very little noise.', 'The house is quiet in the morning.', D, { due: -2, iv: 20, st: 4 }),
  w('stubborn', '/ˈstʌbən/', 'tính từ', 'bướng bỉnh', 'Refusing to change your mind.', 'My stubborn brother never says sorry.', D, { due: -1 }),
  w('borrow', '/ˈbɒrəʊ/', 'động từ', 'mượn', 'To take something and give it back later.', 'Can I borrow your pen?', D, { due: -1, iv: 3, st: 2 }),
  w('gentle', '/ˈdʒentl/', 'tính từ', 'dịu dàng', 'Kind, calm and soft.', 'Her voice was gentle.', S, {}),
  w('hurry', '/ˈhʌri/', 'động từ', 'vội vàng', 'To move or act quickly.', 'We had to hurry to the station.', T, { iv: 8, st: 3 }),
  w('harvest', '/ˈhɑːvɪst/', 'danh từ', 'mùa gặt', 'The time when crops are collected.', 'The whole village helps with the harvest.', S, { isNew: true, iv: 0, st: 0 }),
  w('shelter', '/ˈʃeltə/', 'danh từ', 'nơi trú', 'A place that protects you from the weather.', 'They found shelter under a bridge.', T, { isNew: true, iv: 0, st: 0 }),
  w('linger', '/ˈlɪŋɡə/', 'động từ', 'nán lại', 'To stay somewhere longer than you need to.', 'Guests like to linger after dinner.', S, { isNew: true, iv: 0, st: 0 }),
  w('bitter', '/ˈbɪtə/', 'tính từ', 'đắng', 'With a strong, sharp taste, like black coffee.', 'This tea is too bitter for me.', D, { isNew: true, iv: 0, st: 0 }),
  w('lantern', '/ˈlæntən/', 'danh từ', 'đèn lồng', 'A light inside a case that you can carry.', 'A paper lantern hung by the door.', T, { isNew: true, iv: 0, st: 0 }),
  w('bakery', '/ˈbeɪkəri/', 'danh từ', 'tiệm bánh', 'A shop that sells bread and cakes.', 'The bakery opens at six.', T, { due: 1, iv: 1, st: 0, last: 0 }),
  w('hungry', '/ˈhʌŋɡri/', 'tính từ', 'đói', 'Wanting to eat.', 'The children came home hungry.', D, { due: 2, iv: 2, st: 1, last: 1 }),
  w('umbrella', '/ʌmˈbrelə/', 'danh từ', 'cái ô', 'A thing you hold over your head in the rain.', 'Take an umbrella with you.', T, { due: 4, iv: 4, st: 2, last: 1 }),
  w('coat', '/kəʊt/', 'danh từ', 'áo khoác', 'Warm clothing worn over other clothes.', 'Hang your coat by the door.', D, { due: 50, iv: 50, st: 5, last: 2 }),
  w('happy', '/ˈhæpi/', 'tính từ', 'vui, hạnh phúc', 'Feeling pleased.', 'We were happy to see her.', D, { due: 22, iv: 22, st: 4, last: 2 }),
  w('loaf', '/ləʊf/', 'danh từ', 'ổ bánh mì', 'Bread baked in one piece.', 'He bought a loaf of bread.', S, { due: 3, iv: 3, st: 2, last: 2 }),
];
// Từ tra được trong mockup nhưng chưa lưu.
const x = (text, ipa, pos, senses, forms = []) => ({ text, ipa, pos, senses: senses.map(([vi, en]) => ({ vi, en })), forms });
const DICT = [
  x('curious', '/ˈkjʊəriəs/', 'tính từ', [[null, 'Wanting to know or learn about something.'], [null, 'Strange or unusual.']]),
  x('wander', '/ˈwɒndə/', 'động từ', [['lang thang', 'To walk around with no clear purpose.'], [null, 'Of the mind: to stop paying attention.']], ['wandered', 'wandering', 'wanders']),
  x('warm', '/wɔːm/', 'tính từ', [['ấm', 'Fairly hot in a pleasant way.'], [null, 'Friendly and kind.']]),
  x('library', '/ˈlaɪbrəri/', 'danh từ', [['thư viện', 'A place where you can read and borrow books.']], ['libraries']),
  x('laugh', '/lɑːf/', 'động từ', [['cười', 'To make sounds because something is funny.']], ['laughed', 'laughing']),
];
const STORY = { title: 'The Last Bus', body: [
  'Mina was reluctant to leave the library. Rain was running down the tall windows, and the reading room was quiet. She gathered her books, put on her coat and stepped outside. The last bus had already gone.',
  'So she wandered through the narrow streets of the old town. A baker was closing his shop. He looked at her wet shoes and gave her a small loaf of bread, still warm.',
  '“Take it,” he said. “Nobody should walk home hungry.”',
  'Mina laughed. She had missed her bus, but she was happy.'] };
