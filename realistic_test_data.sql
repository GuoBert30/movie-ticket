USE `movie_ticket_system`;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 影片分类数据 (已有10个分类，继续使用)
-- ============================================

-- ============================================
-- 扩展影片数据 - 添加15部详细描述的影片
-- ============================================
INSERT INTO `films` (`title`, `original_title`, `director`, `actors`, `type`, `duration`, `release_date`, `country`, `language`, `poster_url`, `cover_url`, `trailer_url`, `description`, `rating`, `play_count`, `status`) VALUES
-- 11. 千与千寻
('千与千寻', 'Spirited Away', '宫崎骏', '柊瑠美,入野自由,夏木真理', '动画/奇幻/冒险', 125, '2019-06-21', '日本', '日语', 'https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2557573348.webp', 'https://img1.doubanio.com/view/photo/l_ratio_poster/public/p2557573348.webp', 'https://example.com/trailers/spirited_away.mp4', '10岁的千寻与父母误入幽灵界，父母变成猪，为了拯救父母，她不得不为掌管灵异世界的汤婆婆工作。在浴场工作中，千寻逐渐学会勇敢与独立，最终成功解救父母并找到回家的路。这是一部关于成长、勇气与自我认同的杰作，展现了宫崎骏对人性深刻的洞察和对自然环境的敬畏。影片以其细腻的情感描写、丰富的想象力和独特的东方美学，赢得了全球观众的喜爱。', 9.4, 195000, 1),

-- 12. 盗梦空间
('盗梦空间', 'Inception', '克里斯托弗·诺兰', '莱昂纳多·迪卡普里奥,约瑟夫·戈登-莱维特,艾伦·佩吉', '科幻/动作/惊悚', 148, '2010-09-01', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p513344864.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p513344864.webp', 'https://example.com/trailers/inception.mp4', '道姆·柯布是一位经验老道的窃贼，专门从他人内心盗取珍贵的秘密。然而，当柯布承接了一项几乎不可能完成的任务——在他人梦中植入一个想法——他必须在自己支离破碎的过去中寻找答案，否则将永远无法醒来。这部影片以其复杂精妙的叙事结构、令人窒息的视觉奇观和深刻的主题思考，被誉为二十一世纪最具影响力的科幻电影之一。诺兰导演用层层嵌套的梦境空间探讨了现实与虚幻的边界，以及记忆与情感的永恒主题。', 9.3, 210000, 1),

-- 13. 你的名字
('你的名字', 'Your Name', '新海诚', '神木隆之介,上白石萌音,长泽雅美', '动画/爱情/奇幻', 106, '2016-12-02', '日本', '日语', 'https://img1.doubanio.com/view/photo/s_ratio_poster/public/p2390517398.webp', 'https://img1.doubanio.com/view/photo/l_ratio_poster/public/p2390517398.webp', 'https://example.com/trailers/your_name.mp4', '在深山小镇生活的女高中生宫水三叶，与东京都市的男高中生立花泷在梦中互换了身体。他们以彼此的身份度过了一段奇妙的生活，在不断交替中逐渐产生了深厚的情感羁绊。当他们试图寻找对方时，却发现一个跨越时空的惊人事实……新海诚导演用细腻唯美的画面和真挚动人的情感，讲述了一个关于命运、羁绊和生命的感人故事。影片在日本创下票房奇迹，成为现象级的动画电影。', 8.9, 185000, 1),

-- 14. 辛德勒的名单
('辛德勒的名单', 'Schindler List', '史蒂文·斯皮尔伯格', '连姆·尼森,本·金斯利,拉尔夫·费因斯', '剧情/历史/战争', 195, '1993-12-15', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p492460387.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p492460387.webp', 'https://example.com/trailers/schindler_list.mp4', '1939年，波兰籍犹太人遭到大规模迫害。德国商人奥斯卡·辛德勒来到克拉科夫开设搪瓷工厂，利用自己是纳粹党员的身份，为犹太人提供工作机会，间接拯救了上千名无辜的生命。本片根据真实事件改编，以黑白影像呈现那段黑暗的历史，通过辛德勒这一复杂的人物展现了人性的光辉。斯皮尔伯格以其克制而深沉的导演手法，让观众在历史的沉重中感受到希望与人性的力量。', 9.5, 150000, 1),

-- 15. 忠犬八公的故事
('忠犬八公', 'Hachiko: A Dogs Story', '莱塞·霍尔斯道姆', '理查·基尔,琼·艾伦,萨拉·罗默尔', '剧情/家庭', 93, '2009-06-13', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p524945711.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p524945711.webp', 'https://example.com/trailers/hachiko.mp4', '根据真实故事改编，讲述一位大学教授收养了一只秋田犬，取名八公。每天八公都会送教授到车站，傍晚准时在车站等待教授下班。然而，教授因病去世后，八公依然每天傍晚准时出现在车站，这一等就是十年。本片以其朴素真挚的情感打动了全球观众，展现了宠物对主人无条件的忠诚与爱，也让人反思什么才是生命中最值得珍惜的东西。', 9.4, 170000, 1),

-- 16. 霸王别姬
('霸王别姬', 'Farewell My Concubine', '陈凯歌', '张国荣,张丰毅,巩俐', '剧情/爱情', 171, '1993-07-26', '中国', '中文', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2561716440.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p2561716440.webp', 'https://example.com/trailers/farewell_concubine.mp4', '两位京剧伶人程蝶衣与段小楼，从相识于童年到相伴于乱世，经历了半个多世纪的悲欢离合。程蝶衣对师兄段小楼有着超越师徒的情愫，而段小楼却在时代洪流中与菊仙结婚。三人之间复杂的情感纠葛，在历史的变迁中不断被撕裂与重塑。本片以其史诗般的叙事格局、深沉的历史反思和演员们精湛的表演，被誉为中国电影巅峰之作，也是华语电影在国际上获奖最多的作品之一。', 9.6, 130000, 1),

-- 17. 楚门的世界
('楚门的世界', 'The Truman Show', '彼得·威尔', '金·凯瑞,劳拉·琳妮,诺亚·艾默里奇', '剧情/科幻', 103, '1998-06-01', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p479411970.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p479411970.webp', 'https://example.com/trailers/truman_show.mp4', '楚门从出生就被一个电视制作公司收养，他生活的小镇其实是一个巨大的摄影棚，身边所有人都是演员，而他本人是全球直播节目《楚门的世界》的主角。当楚门逐渐发现这个世界的异常，他开始怀疑并试图逃离这个为他量身打造的虚假世界。本片以独特的视角探讨了真实与虚假、自由与控制、个人与媒体的关系。金·凯瑞贡献了职业生涯中最具深度的表演，将一个意识到自己人生全是被安排的小人物的心路历程展现得淋漓尽致。', 9.3, 165000, 1),

-- 18. 机器人总动员
('机器人总动员', 'WALL·E', '安德鲁·斯坦顿', '本·贝尔特,艾丽莎·奈特,杰夫·格尔林', '动画/科幻/冒险', 98, '2008-06-22', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p449665571.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p449665571.webp', 'https://example.com/trailers/walle.mp4', '公元2805年，地球被人类留下的垃圾淹没，唯一的垃圾清理机器人WALL·E独自在荒凉的地球上日复一日地工作。直到一天，一艘宇宙飞船带来了一个神秘的探测机器人夏娃。WALL·E对夏娃一见钟情，并阴差阳错地踏上了探索宇宙的冒险之旅。本片是皮克斯动画的巅峰之作，前半段几乎没有对白，却用极致的视觉叙事和默片式的幽默展现了机器人之间纯真浪漫的爱情，同时传达了环保与人类文明反思的深刻主题。', 9.3, 180000, 1),

-- 19. 放牛班的春天
('放牛班的春天', 'Les Choristes', '克里斯托夫·巴拉蒂诺', '热拉尔·朱诺,让-巴蒂斯特·莫尼耶,弗朗索瓦·贝雷昂', '剧情/音乐', 97, '2004-10-16', '法国', '法语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2557573348.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p2557573348.webp', 'https://example.com/trailers/choristers.mp4', '1949年的法国乡村，一所名为"池塘底部"的寄宿学校迎来了一位新的音乐老师克莱门特·马修。这所学校专门收留问题少年，校长采用残暴的高压管理方式对待学生。然而马修老师用音乐打开了学生们封闭的心灵，用合唱团的形式重塑了他们的灵魂，也改变了自己的命运。本片以其温暖感人的故事、天籁般的童声合唱和深刻的教育意义打动了全球观众，成为法国电影史上最成功的作品之一。', 9.3, 145000, 1),

-- 20. 搏击俱乐部
('搏击俱乐部', 'Fight Club', '大卫·芬奇', '爱德华·诺顿,布拉德·皮特,海伦娜·邦翰·卡特', '剧情/动作/惊悚', 139, '1999-10-15', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p509146711.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p509146711.webp', 'https://example.com/trailers/fight_club.mp4', '一位患有失眠症的白领遇到了肥皂销售员泰勒·德顿，两人共同创建了一个地下搏击俱乐部，成为现代男性发泄愤怒的场所。然而当泰勒变得越来越激进，主人公开始发现自己与泰勒之间的关系远比想象中复杂……本片是大卫·芬奇的代表作，以其颠覆性的叙事结构、对消费主义的尖锐批判和对身份认同的深刻探讨而闻名。影片结尾的反转被誉为电影史上最出人意料的结局之一，布拉德·皮特的表演也成为了银幕经典。', 9.0, 155000, 1),

-- 21. 疯狂石头
('疯狂的石头', 'Crazy Stone', '宁浩', '郭涛,刘桦,连晋,黄渤', '喜剧/犯罪', 106, '2006-06-30', '中国', '中文', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p452003147.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p452003147.webp', 'https://example.com/trailers/crazy_stone.mp4', '濒临倒闭的工艺品厂在推倒重建时发现了一块价值连城的翡翠，厂长老谢决定举办展览以拯救工厂。与此同时，一群小偷和国际大盗也盯上了这块翡翠，各路人马在重庆罗汉寺附近展开了一场荒诞疯狂的夺宝大战。宁浩导演借鉴盖·里奇的多线叙事手法，将一个简单的故事讲得环环相扣、妙趣横生。全片充满黑色幽默，展现了中国底层社会的众生相，是华语喜剧电影的重要突破。', 8.5, 120000, 1),

-- 22. 少年派的奇幻漂流
('少年派的奇幻漂流', 'Life of Pi', '李安', '苏拉·沙玛,伊尔凡·可汗,阿迪尔·侯赛因', '奇幻/冒险/剧情', 127, '2012-11-22', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p455705870.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p455705870.webp', 'https://example.com/trailers/life_of_pi.mp4', '少年派的父亲经营一家动物园，全家决定移民加拿大。然而货船在太平洋沉没，派的家人全部遇难，只有派和一只名叫理查德·帕克的孟加拉虎幸存。他们在救生船上漂流了227天，经历了难以置信的奇幻冒险。李安以其擅长的东方哲学思维，用一个看似奇幻的故事探讨了信仰与理性、人性与兽性、生与死等永恒主题。影片的3D特效镜头美轮美奂，被认为是技术、艺术与思想完美结合的典范。', 9.1, 175000, 1),

-- 23. 看不见的客人
('看不见的客人', 'Contratiempo', '奥利奥尔·保罗', '马里奥·阿马斯,巴巴拉·莱尼,何塞·科罗纳多', '悬疑/惊悚/犯罪', 106, '2016-09-16', '西班牙', '西班牙语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2544312789.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p2544312789.webp', 'https://example.com/trailers/contratiempo.mp4', '年轻企业家艾德里安被指控在酒店房间内杀害了他的情人劳拉，他聘请了从未输过官司的金牌女律师弗吉尼亚来为自己辩护。在连续的对话中，案件真相被一层层抽丝剥茧，每次以为接近真相时都会出现意想不到的反转。西班牙导演奥利奥尔·保罗展现了教科书级别的悬疑叙事技巧，全片十余次反转每一次都逻辑严密、令人信服。作为一部小成本悬疑片，本片在全球范围内取得了巨大的商业成功和口碑认可。', 8.8, 140000, 1),

-- 24. 鬼灭之刃 剧场版
('鬼灭之刃 剧场版：无限列车篇', 'Demon Slayer: Mugen Train', '外崎春雄', '花江夏树,鬼头明里,下野纮,松冈祯丞', '动画/动作/奇幻', 117, '2020-10-16', '日本', '日语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2622628866.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p2622628866.webp', 'https://example.com/trailers/demon_slayer.mp4', '炭治郎一行人登上无限列车，任务是与十二鬼月下弦之壹的鬼舞辻无惨展开决战。在列车上，他们遇到了炎柱·炼狱杏寿郎。然而就在众人以为可以安全度过一夜时，鬼的袭击突然降临。炭治郎与炼狱杏寿郎联手对抗恶鬼，在激烈的战斗中展现了人类与鬼之间残酷而悲壮的对决。本片以精湛的动画制作水准、震撼的视觉表现和感人的情感内核，成为日本票房最高的电影之一，将日本动画的影响力推向了新的高度。', 8.9, 165000, 1),

-- 25. 蝙蝠侠：黑暗骑士
('蝙蝠侠：黑暗骑士', 'The Dark Knight', '克里斯托弗·诺兰', '克里斯蒂安·贝尔,希斯·莱杰,艾伦·艾克哈特', '动作/犯罪/剧情', 152, '2008-07-14', '美国', '英语', 'https://img9.doubanio.com/view/photo/s_ratio_poster/public/p2561716440.webp', 'https://img9.doubanio.com/view/photo/l_ratio_poster/public/p2561716440.webp', 'https://example.com/trailers/dark_knight.mp4', '在高谭市，蝙蝠侠面对着一个更加危险对手——小丑。不同于以往只追求财富和权力的反派，小丑的目标是证明所谓的正义和秩序只是一个笑话，他要向世人展示每个人都可以轻易堕落的丑恶本质。在与小丑的终极博弈中，蝙蝠侠不得不做出艰难的抉择，哥谭市的秩序与秩序守护者自身都面临着严峻的考验。希斯·莱杰凭借本片中对小丑的巅峰演绎获得了奥斯卡最佳男配角，这一角色也成为了电影史上最具标志性的反派形象之一。', 9.2, 195000, 1);

-- ============================================
-- 更新影片分类关系
-- ============================================
INSERT INTO `film_category_relations` (`film_id`, `category_id`) VALUES
-- 千与千寻 (11) - 动画、奇幻
(11, 7), (11, 4),
-- 盗梦空间 (12) - 科幻、动作、悬疑
(12, 4), (12, 1), (12, 5),
-- 你的名字 (13) - 动画、爱情、奇幻
(13, 7), (13, 3), (13, 4),
-- 辛德勒的名单 (14) - 剧情、战争
(14, 9), (14, 10),
-- 忠犬八公 (15) - 剧情、家庭
(15, 9), (15, 9),
-- 霸王别姬 (16) - 剧情、爱情
(16, 9), (16, 3),
-- 楚门的世界 (17) - 剧情、科幻
(17, 9), (17, 4),
-- 机器人总动员 (18) - 动画、科幻、喜剧
(18, 7), (18, 4), (18, 2),
-- 放牛班的春天 (19) - 剧情
(19, 9),
-- 搏击俱乐部 (20) - 剧情、动作、悬疑
(20, 9), (20, 1), (20, 5),
-- 疯狂石头 (21) - 喜剧、犯罪
(21, 2), (21, 5),
-- 少年派的奇幻漂流 (22) - 奇幻、冒险、剧情
(22, 4), (22, 2), (22, 9),
-- 看不见的客人 (23) - 悬疑、惊悚
(23, 5), (23, 6),
-- 鬼灭之刃 (24) - 动画、动作、奇幻
(24, 7), (24, 1), (24, 4),
-- 蝙蝠侠：黑暗骑士 (25) - 动作、犯罪、剧情
(25, 1), (25, 5), (25, 9);

-- ============================================
-- 扩展影院数据 - 添加5家新影院
-- ============================================
INSERT INTO `cinemas` (`name`, `address`, `phone`, `city`, `district`, `longitude`, `latitude`, `facilities`, `description`, `hall_count`, `status`) VALUES
-- 9. CGV影城(成都春熙路店)
('CGV影城(成都春熙路店)', '四川省成都市锦江区春熙路群光广场7-8楼', '028-87659999', '成都', '锦江区', 104.085183, 30.658739, 'IMAX厅,杜比全景声,4DX厅,3D厅,情侣厅', '位于成都最繁华的春熙路商圈，是成都首家CGV影城，拥有西南地区最大的IMAX银幕。影城设计融合了现代科技与巴蜀文化元素，为观众提供沉浸式的观影体验。', 10, 1),

-- 10. 百丽宫影城(杭州万象城店)
('百丽宫影城(杭州万象城店)', '浙江省杭州市江干区富春路701号万象城4楼', '0571-89705999', '杭州', '江干区', 120.212012, 30.247989, 'IMAX厅,杜比全景声,RealD 3D厅,4DX厅,儿童厅', '杭州高端影城标杆，LUXE终极银幕带来前所未有的视觉体验。影城配备头等舱般的座椅和贴心的服务，是杭州商务接待和情侣约会的首选场所。', 8, 1),

-- 11. 英皇电影城(南京新街口店)
('英皇电影城(南京新街口店)', '江苏省南京市秦淮区中山南路1号新街口百货商店8楼', '025-84705999', '南京', '秦淮区', 118.794367, 32.044272, 'IMAX厅,杜比全景声,3D厅,VIP厅', '位于中华第一商圈新街口，交通便利。影城延续英皇集团的高端定位，提供优质的服务和舒适的观影环境，是南京市民观影的首选之地。', 7, 1),

-- 12. 太平洋影城(武汉光谷店)
('太平洋影城(武汉光谷店)', '湖北省武汉市洪山区珞喻路726号光谷世界城广场4楼', '027-87777999', '武汉', '洪山区', 114.406622, 30.472256, 'IMAX厅,杜比全景声,4DX厅,3D厅,儿童厅', '光谷核心商圈大型影城，配套设施齐全。影城定期举办电影见面会和首映礼，是武汉年轻人聚集的潮流文化地标。', 9, 1),

-- 13. 奥斯卡国际影城(西安小寨店)
('奥斯卡国际影城(西安小寨店)', '陕西省西安市雁塔区长安中路88号赛格国际购物中心9楼', '029-88666999', '西安', '雁塔区', 108.948208, 34.223353, 'IMAX厅,杜比全景声,RealD 3D厅,4DX厅,情侣厅,按摩椅厅', '西北地区规模最大的影城之一，位于网红城市西安的潮流地标赛格购物中心。影城融合了古都文化元素与现代科技，为观众带来独特的观影体验。', 12, 1);

-- ============================================
-- 为新影院添加影厅数据
-- ============================================
INSERT INTO `halls` (`cinema_id`, `name`, `total_seats`, `row_count`, `col_count`, `layout_config`, `facilities`, `type`, `status`) VALUES
-- CGV影城(成都春熙路店)
(9, '1号IMAX厅', 280, 14, 20, '{"rows": 14, "cols": 20, "aisles": [5, 15]}', 'IMAX,杜比全景声,3D', 'IMAX厅', 1),
(9, '2号杜比全景声厅', 200, 10, 20, '{"rows": 10, "cols": 20, "aisles": [5, 15]}', '杜比全景声,3D', '杜比全景声厅', 1),
(9, '3号4DX厅', 140, 10, 14, '{"rows": 10, "cols": 14, "aisles": [4, 10]}', '4DX,3D', '4DX厅', 1),
(9, '4号普通厅', 160, 10, 16, '{"rows": 10, "cols": 16, "aisles": [4, 12]}', '3D', '普通厅', 1),
-- 百丽宫影城(杭州万象城店)
(10, '1号LUXE巨幕厅', 240, 12, 20, '{"rows": 12, "cols": 20, "aisles": [5, 15]}', 'LUXE终极银幕,杜比全景声', 'LUXE巨幕厅', 1),
(10, '2号杜比全景声厅', 180, 10, 18, '{"rows": 10, "cols": 18, "aisles": [4, 13]}', '杜比全景声,3D', '杜比全景声厅', 1),
(10, '3号VIP厅', 80, 8, 10, '{"rows": 8, "cols": 10, "aisles": [4]}', '真皮沙发,独立音响', 'VIP厅', 1),
-- 英皇电影城(南京新街口店)
(11, '1号IMAX厅', 220, 11, 20, '{"rows": 11, "cols": 20, "aisles": [5, 15]}', 'IMAX,杜比全景声,3D', 'IMAX厅', 1),
(11, '2号普通厅', 150, 10, 15, '{"rows": 10, "cols": 15, "aisles": [4, 11]}', '3D', '普通厅', 1),
-- 太平洋影城(武汉光谷店)
(12, '1号IMAX厅', 260, 13, 20, '{"rows": 13, "cols": 20, "aisles": [5, 15]}', 'IMAX,杜比全景声,3D', 'IMAX厅', 1),
(12, '2号4DX厅', 130, 10, 13, '{"rows": 10, "cols": 13, "aisles": [3, 10]}', '4DX,3D', '4DX厅', 1),
(12, '3号杜比全景声厅', 190, 10, 19, '{"rows": 10, "cols": 19, "aisles": [4, 14]}', '杜比全景声,3D', '杜比全景声厅', 1),
(12, '4号儿童厅', 100, 8, 13, '{"rows": 8, "cols": 13, "aisles": [3, 10]}', '儿童座椅,3D', '儿童厅', 1),
-- 奥斯卡国际影城(西安小寨店)
(13, '1号IMAX厅', 300, 15, 20, '{"rows": 15, "cols": 20, "aisles": [6, 15]}', 'IMAX,杜比全景声,3D', 'IMAX厅', 1),
(13, '2号杜比全景声厅', 220, 11, 20, '{"rows": 11, "cols": 20, "aisles": [5, 15]}', '杜比全景声,3D', '杜比全景声厅', 1),
(13, '3号4DX厅', 150, 10, 15, '{"rows": 10, "cols": 15, "aisles": [4, 11]}', '4DX,3D', '4DX厅', 1),
(13, '4号按摩椅厅', 120, 8, 15, '{"rows": 8, "cols": 15, "aisles": [4, 11]}', '按摩椅,3D', '按摩椅厅', 1),
(13, '5号情侣厅', 60, 6, 10, '{"rows": 6, "cols": 10, "aisles": []}', '情侣座椅,3D', '情侣厅', 1);

-- ============================================
-- 为新影厅添加座位数据
-- ============================================
-- CGV影城(成都春熙路店) - 1号IMAX厅 (280个座位)
INSERT INTO `seats` (`hall_id`, `row_num`, `col_num`, `seat_code`, `type`, `status`)
SELECT 9, row_num, col_num, 
       CONCAT(CHAR(64 + row_num), col_num), 
       CASE WHEN row_num IN (1, 2) THEN 3 ELSE 1 END,
       1
FROM (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14) rows
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) cols
ORDER BY row_num, col_num;

-- 百丽宫影城(杭州万象城店) - 1号LUXE巨幕厅 (240个座位)
INSERT INTO `seats` (`hall_id`, `row_num`, `col_num`, `seat_code`, `type`, `status`)
SELECT 10, row_num, col_num, 
       CONCAT(CHAR(64 + row_num), col_num), 
       CASE WHEN row_num IN (1, 2) THEN 3 ELSE 1 END,
       1
FROM (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12) rows
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) cols
ORDER BY row_num, col_num;

-- 英皇电影城(南京新街口店) - 1号IMAX厅 (220个座位)
INSERT INTO `seats` (`hall_id`, `row_num`, `col_num`, `seat_code`, `type`, `status`)
SELECT 11, row_num, col_num, 
       CONCAT(CHAR(64 + row_num), col_num), 
       CASE WHEN row_num IN (1, 2) THEN 3 ELSE 1 END,
       1
FROM (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11) rows
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) cols
ORDER BY row_num, col_num;

-- 太平洋影城(武汉光谷店) - 1号IMAX厅 (260个座位)
INSERT INTO `seats` (`hall_id`, `row_num`, `col_num`, `seat_code`, `type`, `status`)
SELECT 12, row_num, col_num, 
       CONCAT(CHAR(64 + row_num), col_num), 
       CASE WHEN row_num IN (1, 2) THEN 3 ELSE 1 END,
       1
FROM (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13) rows
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) cols
ORDER BY row_num, col_num;

-- 奥斯卡国际影城(西安小寨店) - 1号IMAX厅 (300个座位)
INSERT INTO `seats` (`hall_id`, `row_num`, `col_num`, `seat_code`, `type`, `status`)
SELECT 13, row_num, col_num, 
       CONCAT(CHAR(64 + row_num), col_num), 
       CASE WHEN row_num IN (1, 2) THEN 3 ELSE 1 END,
       1
FROM (SELECT 1 row_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15) rows
CROSS JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) cols
ORDER BY row_num, col_num;

-- ============================================
-- 添加更多排片数据
-- ============================================
INSERT INTO `schedules` (`cinema_id`, `hall_id`, `film_id`, `start_time`, `end_time`, `price`, `booked_seats`, `remaining_seats`, `status`) VALUES
-- CGV影城(成都春熙路店)
(9, 9, 11, '2024-02-08 10:30:00', '2024-02-08 12:35:00', 75.00, 0, 280, 1),
(9, 9, 11, '2024-02-08 14:30:00', '2024-02-08 16:35:00', 75.00, 0, 280, 1),
(9, 9, 11, '2024-02-08 19:30:00', '2024-02-08 21:35:00', 80.00, 0, 280, 1),
(9, 10, 12, '2024-02-08 11:00:00', '2024-02-08 13:28:00', 70.00, 0, 200, 1),
(9, 10, 12, '2024-02-08 15:00:00', '2024-02-08 17:28:00', 70.00, 0, 200, 1),
(9, 11, 25, '2024-02-08 10:00:00', '2024-02-08 12:32:00', 65.00, 0, 140, 1),
(9, 11, 25, '2024-02-08 14:00:00', '2024-02-08 16:32:00', 65.00, 0, 140, 1),
-- 百丽宫影城(杭州万象城店)
(10, 14, 13, '2024-02-08 10:00:00', '2024-02-08 11:46:00', 80.00, 0, 240, 1),
(10, 14, 13, '2024-02-08 14:00:00', '2024-02-08 15:46:00', 80.00, 0, 240, 1),
(10, 14, 13, '2024-02-08 18:00:00', '2024-02-08 19:46:00', 85.00, 0, 240, 1),
(10, 15, 14, '2024-02-08 11:00:00', '2024-02-08 14:15:00', 90.00, 0, 180, 1),
(10, 15, 14, '2024-02-08 16:00:00', '2024-02-08 19:15:00', 90.00, 0, 180, 1),
-- 英皇电影城(南京新街口店)
(11, 16, 16, '2024-02-08 10:00:00', '2024-02-08 12:51:00', 70.00, 0, 220, 1),
(11, 16, 16, '2024-02-08 14:00:00', '2024-02-08 16:51:00', 70.00, 0, 220, 1),
(11, 16, 16, '2024-02-08 19:00:00', '2024-02-08 21:51:00', 75.00, 0, 220, 1),
-- 太平洋影城(武汉光谷店)
(12, 17, 22, '2024-02-08 09:30:00', '2024-02-08 11:37:00', 65.00, 0, 260, 1),
(12, 17, 22, '2024-02-08 13:30:00', '2024-02-08 15:37:00', 65.00, 0, 260, 1),
(12, 17, 22, '2024-02-08 18:30:00', '2024-02-08 20:37:00', 70.00, 0, 260, 1),
(12, 18, 18, '2024-02-08 10:30:00', '2024-02-08 12:08:00', 55.00, 0, 130, 1),
(12, 18, 18, '2024-02-08 14:30:00', '2024-02-08 16:08:00', 55.00, 0, 130, 1),
-- 奥斯卡国际影城(西安小寨店)
(13, 22, 23, '2024-02-08 10:00:00', '2024-02-08 11:46:00', 60.00, 0, 300, 1),
(13, 22, 23, '2024-02-08 13:00:00', '2024-02-08 14:46:00', 60.00, 0, 300, 1),
(13, 22, 23, '2024-02-08 17:00:00', '2024-02-08 18:46:00', 65.00, 0, 300, 1),
(13, 23, 24, '2024-02-08 11:00:00', '2024-02-08 12:57:00', 75.00, 0, 220, 1),
(13, 23, 24, '2024-02-08 15:00:00', '2024-02-08 16:57:00', 75.00, 0, 220, 1),
(13, 24, 20, '2024-02-08 10:00:00', '2024-02-08 12:19:00', 70.00, 0, 150, 1),
(13, 24, 20, '2024-02-08 14:00:00', '2024-02-08 16:19:00', 70.00, 0, 150, 1);

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 输出统计信息
SELECT '扩展数据插入完成!' AS message;
SELECT COUNT(*) AS total_films FROM films;
SELECT COUNT(*) AS total_cinemas FROM cinemas;
SELECT COUNT(*) AS total_halls FROM halls;
SELECT COUNT(*) AS total_seats FROM seats;
SELECT COUNT(*) AS total_schedules FROM schedules;
