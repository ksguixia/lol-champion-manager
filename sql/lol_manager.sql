-- ============================================================
-- 英雄联盟英雄图鉴与攻略管理系统 数据库初始化脚本
-- MySQL 8.0+ / utf8mb4
-- 使用方式：mysql -u root -p < sql/lol_manager.sql
-- 默认账号：admin / admin123（管理员），demo / demo123（普通用户）
-- ============================================================

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS lol_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE lol_manager;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS guides;
DROP TABLE IF EXISTS champion_spells;
DROP TABLE IF EXISTS champions;
DROP TABLE IF EXISTS lanes;
DROP TABLE IF EXISTS hero_roles;
DROP TABLE IF EXISTS forces;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  display_name VARCHAR(50) NOT NULL,
  email VARCHAR(100) DEFAULT NULL,
  user_role VARCHAR(20) NOT NULL DEFAULT 'USER',
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户';

CREATE TABLE forces (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  banner_cid VARCHAR(50) DEFAULT NULL,
  lore TEXT,
  PRIMARY KEY (id),
  UNIQUE KEY uk_forces_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='英雄地区字典';

CREATE TABLE hero_roles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_hero_roles_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='英雄定位字典';

CREATE TABLE lanes (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_lanes_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分路字典';

CREATE TABLE champions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  cid VARCHAR(50) NOT NULL,
  name VARCHAR(50) NOT NULL,
  title VARCHAR(80) DEFAULT NULL,
  force_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  lane_id BIGINT NOT NULL,
  difficulty INT NOT NULL DEFAULT 4,
  description VARCHAR(1000) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_champions_cid (cid),
  KEY idx_champions_force (force_id),
  KEY idx_champions_role (role_id),
  KEY idx_champions_lane (lane_id),
  KEY idx_champions_name (name),
  CONSTRAINT fk_champions_force FOREIGN KEY (force_id) REFERENCES forces (id),
  CONSTRAINT fk_champions_role FOREIGN KEY (role_id) REFERENCES hero_roles (id),
  CONSTRAINT fk_champions_lane FOREIGN KEY (lane_id) REFERENCES lanes (id),
  CONSTRAINT chk_champions_difficulty CHECK (difficulty BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='英雄主数据';

CREATE TABLE champion_spells (
  id BIGINT NOT NULL AUTO_INCREMENT,
  champion_id BIGINT NOT NULL,
  slot_key VARCHAR(30) NOT NULL,
  name VARCHAR(80) NOT NULL,
  icon_file VARCHAR(100) DEFAULT NULL,
  tip VARCHAR(500) DEFAULT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_spells_champion (champion_id),
  CONSTRAINT fk_spells_champion FOREIGN KEY (champion_id) REFERENCES champions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='英雄技能';

CREATE TABLE guides (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL,
  content TEXT NOT NULL,
  champion_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  reject_reason VARCHAR(500) DEFAULT NULL,
  reviewer_id BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  submitted_at DATETIME DEFAULT NULL,
  reviewed_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_guides_status (status),
  KEY idx_guides_champion (champion_id),
  KEY idx_guides_author (author_id),
  KEY idx_guides_reviewer (reviewer_id),
  CONSTRAINT fk_guides_champion FOREIGN KEY (champion_id) REFERENCES champions (id),
  CONSTRAINT fk_guides_author FOREIGN KEY (author_id) REFERENCES users (id),
  CONSTRAINT fk_guides_reviewer FOREIGN KEY (reviewer_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='英雄攻略投稿';

CREATE TABLE favorites (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  champion_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorites_user_champion (user_id, champion_id),
  KEY idx_favorites_champion (champion_id),
  CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_favorites_champion FOREIGN KEY (champion_id) REFERENCES champions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户收藏';

-- 默认账号（BCrypt 加密）
INSERT INTO users (id, username, password, display_name, email, user_role, enabled, created_at) VALUES
(1, 'admin', '$2b$10$2OcNmDirSmK/ahNkfU2V6.2QOeD86fkLCYw8NQm3whrIEV8CbNbCe', '系统管理员', 'admin@lol.local', 'ADMIN', 1, '2026-12-01 09:00:00'),
(2, 'demo', '$2b$10$.rj3NUkb8DTFOOPkZwGpOOSDKdobRhBmz/x388SzVbafA0yFt9mPm', '峡谷召唤师', 'demo@lol.local', 'USER', 1, '2026-12-01 09:10:00');

INSERT INTO forces (id, name, banner_cid, lore) VALUES
(1, '德玛西亚', 'Garen', '德玛西亚是一个法理至上的强大王国，以禁魔石为根基建立。符文战争后，逃避魔法迫害的难民发现这种能压制魔法的白色岩石，以此筑起高墙。德玛西亚人崇尚正义、荣耀与责任，但对魔法的恐惧演变为对法师的系统性压迫。搜魔人猎捕任何使用魔法的人，而拉克丝这样天生拥有魔法力量的贵族，正被迫在家族忠诚与法师同胞之间做出选择。'),
(2, '艾欧尼亚', 'Yasuo', '艾欧尼亚是位于符文之地东北部的群岛地区，被称为“初生之土”。这片土地充盈着原生魔法，人民崇尚与自然和谐共处，长期没有常备军队。约十二年前，诺克萨斯的入侵彻底打破了千年平衡。虽然艾欧尼亚最终在普雷西典等战役中艰难取胜，但战争留下了深刻创伤，内部理念剧烈分裂：均衡教派与朔极武僧希望回归田园传统，影流与纳沃利兄弟会则主张军事化复仇。'),
(3, '诺克萨斯', 'Darius', '诺克萨斯坐落在瓦罗兰大陆远东中心，由残暴的诺克西人部落联合而成。它不择手段地追求强大权力，重视力量而非出身，任何人只要展现出必要的能力，都能在诺克萨斯获得权力与尊敬。帝国历经莫德凯撒的暴政、黑色玫瑰的操纵与三权鼎立，斯维因夺权后开启了新纪元。诺克萨斯对艾欧尼亚的侵略是近年来符文之地最大的战争事件之一。'),
(4, '祖安', 'Jinx', '祖安是位于皮尔特沃夫下方峡谷中的城邦，被滥用的科技和魔法所扭曲。政府对实验的松散管理让这里成为危险之地，却也催生了瓦洛兰最密集的化学研究中心与炼金工业。炼金男爵之间维持着松散的联盟，底层的拾荒者在剧毒区寻找可再利用的物资。金克丝、艾克、辛吉德、维克托……祖安的天才与疯子共享同一片被污染的空气。'),
(5, '巨神峰', 'Leona', '巨神峰是符文之地的世界之巅，完全由坚硬山石构成，终年沐浴烈日。山脚下生活着拉阔尔人等游牧部族，烈阳教派在此占据统治地位，而皎月教派则在暗处秘密崇拜月亮。许多传奇故事都与巨神峰有关：被灌注神力的武士、坠入凡间的星界神明、沉睡的上古巨人。梦想家、疯人和冒险者从各地前来攀登，但巨峰判定大多数人不具资格。'),
(6, '恕瑞玛', 'Azir', '恕瑞玛帝国曾统治一整块大陆，由天神战士组成的飞升者大军所向无敌。然而末代皇帝阿兹尔的飞升仪式以失败告终，帝国化为废墟，昔日荣光只剩神话。如今大多数居民在无情的沙漠中寻找生存物资，少数人潜入失落墓穴寻找不应被挖掘的宝物。近来沙漠中心传出风声：阿兹尔回来了，他要带领恕瑞玛走向新的奇迹时代。');

INSERT INTO hero_roles (id, name) VALUES
(1, '法师'),
(2, '刺客'),
(3, '战士'),
(4, '坦克'),
(5, '射手'),
(6, '辅助');

INSERT INTO lanes (id, name) VALUES
(1, '上单'),
(2, '打野'),
(3, '中单'),
(4, '下路'),
(5, '辅助');

INSERT INTO champions (id, cid, name, title, force_id, role_id, lane_id, difficulty, description, created_at, updated_at) VALUES
(1, 'Garen', '盖伦', '德玛西亚之力', 1, 3, 1, 4, '德玛西亚的坚毅战士，以旋转大剑压制敌人。', NOW(), NOW()),
(2, 'Lux', '拉克丝', '光辉女郎', 1, 1, 3, 4, '德玛西亚的光魔法师，隐藏着不被王国允许的光明魔法。', NOW(), NOW()),
(3, 'JarvanIV', '嘉文四世', '德玛西亚皇子', 1, 3, 2, 4, '德玛西亚的皇子，以长矛与旗帜统领战场。', NOW(), NOW()),
(4, 'Fiora', '菲奥娜', '无双剑姬', 1, 3, 1, 7, '德玛西亚的决斗大师，以精准的剑术击破破绽。', NOW(), NOW()),
(5, 'Vayne', '薇恩', '暗夜猎手', 1, 5, 4, 7, '德玛西亚的暗夜猎手，以银弩猎杀黑暗中的怪物。', NOW(), NOW()),
(6, 'Sylas', '塞拉斯', '解脱者', 1, 1, 3, 7, '德玛西亚的锁链法师，窃取敌人终极技能以反抗压迫。', NOW(), NOW()),
(7, 'Yasuo', '亚索', '疾风剑豪', 2, 2, 3, 7, '艾欧尼亚的流浪剑客，御风而行，踏前斩敌。', NOW(), NOW()),
(8, 'Ahri', '阿狸', '九尾妖狐', 2, 1, 3, 4, '艾欧尼亚的九尾狐，以魅惑与灵魄碎片穿梭战场。', NOW(), NOW()),
(9, 'LeeSin', '李青', '盲僧', 2, 3, 2, 4, '艾欧尼亚的盲眼武僧，以音波与回旋踢掌控节奏。', NOW(), NOW()),
(10, 'Zed', '劫', '影流之主', 2, 2, 3, 7, '影流教派的领袖，以影分身与禁奥义瞬杀目标。', NOW(), NOW()),
(11, 'Irelia', '艾瑞莉娅', '刀锋舞者', 2, 3, 1, 7, '艾欧尼亚的刀锋舞者，以飞舞的刀片守卫初生之土。', NOW(), NOW()),
(12, 'Karma', '卡尔玛', '天启者', 2, 1, 5, 4, '艾欧尼亚的灵魂导师，以灵光与梵咒守护平衡。', NOW(), NOW()),
(13, 'Darius', '德莱厄斯', '诺克萨斯之手', 3, 3, 1, 4, '诺克萨斯的力量象征，以出血与断头台碾压对手。', NOW(), NOW()),
(14, 'Katarina', '卡特琳娜', '不祥之刃', 3, 2, 3, 7, '诺克萨斯的匕首刺客，以瞬步与死亡莲华收割战场。', NOW(), NOW()),
(15, 'Swain', '斯维因', '诺克萨斯统领', 3, 1, 3, 4, '诺克萨斯的大统领，以恶魔之手与战略视野支配帝国。', NOW(), NOW()),
(16, 'Leblanc', '乐芙兰', '诡术妖姬', 3, 2, 3, 7, '黑色玫瑰的操纵者，以幻象与谎言编织诺克萨斯的暗面。', NOW(), NOW()),
(17, 'Riven', '锐雯', '放逐之刃', 3, 3, 1, 7, '诺克萨斯的流亡剑士，以断剑与连招追寻救赎。', NOW(), NOW()),
(18, 'Mordekaiser', '莫德凯撒', '铁铠冥魂', 3, 3, 1, 4, '曾经的诺克萨斯暴君，以冥界铁铠重返人间。', NOW(), NOW()),
(19, 'Jinx', '金克丝', '暴走萝莉', 4, 5, 4, 4, '祖安的疯狂枪手，以火箭与机枪制造混乱。', NOW(), NOW()),
(20, 'Ekko', '艾克', '时间刺客', 4, 2, 2, 7, '祖安的时间操控者，以回溯与时空断裂改写战局。', NOW(), NOW()),
(21, 'Blitzcrank', '布里茨', '蒸汽机器人', 4, 6, 5, 2, '祖安的机械钩爪，以静电力场与火箭抓取开团。', NOW(), NOW()),
(22, 'Singed', '辛吉德', '炼金术士', 4, 4, 1, 4, '祖安的化学家，以毒雾与疯狂药剂戏弄敌人。', NOW(), NOW()),
(23, 'Viktor', '维克托', '机械先驱', 4, 1, 3, 7, '祖安的机械先驱，以海克斯科技追求“光荣的进化”。', NOW(), NOW()),
(24, 'DrMundo', '蒙多医生', '祖安狂人', 4, 4, 1, 2, '祖安的疯狂医生，以化学强化身躯无视伤害。', NOW(), NOW()),
(25, 'Leona', '蕾欧娜', '曙光女神', 5, 4, 5, 4, '巨神峰的烈阳化身，以日光控制链开团。', NOW(), NOW()),
(26, 'Pantheon', '潘森', '不屈之枪', 5, 3, 1, 4, '巨神峰的战争星灵，以长枪与盾牌压制敌人。', NOW(), NOW()),
(27, 'Diana', '黛安娜', '皎月女神', 5, 3, 2, 4, '巨神峰的皎月信徒，以月刃与月华守护被压抑的信仰。', NOW(), NOW()),
(28, 'Taric', '塔里克', '瓦洛兰之盾', 5, 6, 5, 4, '巨神峰的守护者，以宝石与星光庇护盟友。', NOW(), NOW()),
(29, 'Zoe', '佐伊', '暮光星灵', 5, 1, 3, 7, '巨神峰的暮光星灵，以顽皮与宇宙魔法扰乱战场。', NOW(), NOW()),
(30, 'Soraka', '索拉卡', '众星之子', 5, 6, 5, 2, '巨神峰的星界医者，以星辰之力治愈众生。', NOW(), NOW()),
(31, 'Azir', '阿兹尔', '沙漠皇帝', 6, 1, 3, 7, '恕瑞玛的皇帝，以沙兵与禁军之墙主宰团战。', NOW(), NOW()),
(32, 'Renekton', '雷克顿', '荒漠屠夫', 6, 3, 1, 4, '恕瑞玛的鳄鱼，以怒气与终极统治压制对手。', NOW(), NOW()),
(33, 'Nasus', '内瑟斯', '沙漠死神', 6, 3, 1, 2, '恕瑞玛的飞升者，以汲魂痛击无限成长。', NOW(), NOW()),
(34, 'Sivir', '希维尔', '战争女神', 6, 5, 4, 2, '恕瑞玛的雇佣兵，以回旋镖与法术护盾穿梭战场。', NOW(), NOW()),
(35, 'Taliyah', '塔莉垭', '岩雀', 6, 1, 3, 7, '恕瑞玛的岩石编织者，以操控地形改变战局。', NOW(), NOW()),
(36, 'Xerath', '泽拉斯', '远古巫灵', 6, 1, 3, 7, '恕瑞玛的飞升失败者，以纯粹能量形态追求力量。', NOW(), NOW());

INSERT INTO champion_spells (champion_id, slot_key, name, icon_file, tip, sort_order) VALUES
(1, '被动', '坚韧', 'Garen_Passive', '脱战后持续回复生命值。', 0),
(1, 'Q', '致命打击', 'GarenQ', '移除减速并加速，下次攻击沉默目标。', 1),
(1, 'W', '勇气', 'GarenW', '短时间内减少所受伤害并获得韧性。', 2),
(1, 'E', '审判', 'GarenE', '旋转大剑持续伤害周围敌人。', 3),
(1, 'R', '德玛西亚正义', 'GarenR', '对低血量目标造成真实伤害斩杀。', 4),
(2, '被动', '光芒四射', 'Lux_Passive', '技能命中后普攻点燃目标造成额外伤害。', 0),
(2, 'Q', '光之束缚', 'LuxQ', '发射光球禁锢命中的敌人。', 1),
(2, 'W', '曲光屏障', 'LuxW', '投掷法杖为友军提供护盾。', 2),
(2, 'E', '透光奇点', 'LuxE', '区域减速并在引爆时造成伤害。', 3),
(2, 'R', '终极闪光', 'LuxR', '超远距离光束，可收割残血。', 4),
(3, '被动', '战争律动', 'JarvanIV_Passive', '首次攻击造成额外物理伤害。', 0),
(3, 'Q', '巨龙撞击', 'JarvanIVQ', '长矛突刺并减少目标护甲。', 1),
(3, 'W', '黄金圣盾', 'JarvanIVW', '获得护盾并减速周围敌人。', 2),
(3, 'E', '德邦军旗', 'JarvanIVE', '插旗为友军提供攻速，可配合Q击飞。', 3),
(3, 'R', '天崩地裂', 'JarvanIVR', '跃向目标并创造环形地形困住敌人。', 4),
(4, '被动', '决斗之舞', 'Fiora_Passive', '标记敌方英雄的破绽，击中后回复生命并加速。', 0),
(4, 'Q', '破空斩', 'FioraQ', '向目标方向突刺并攻击破绽。', 1),
(4, 'W', '劳伦特心眼刀', 'FioraW', '招架伤害并反击减速。', 2),
(4, 'E', '夺命连刺', 'FioraE', '两次快速攻击，第二次必定暴击。', 3),
(4, 'R', '无双挑战', 'FioraR', '标记四个破绽，全部击破后生成回血区域。', 4),
(5, '被动', '暗夜猎手', 'Vayne_Passive', '向敌方英雄移动时获得移速加成。', 0),
(5, 'Q', '闪避突袭', 'VayneQ', '翻滚并强化下次普攻。', 1),
(5, 'W', '圣银弩箭', 'VayneW', '每第三次攻击造成基于最大生命值的真实伤害。', 2),
(5, 'E', '恶魔审判', 'VayneE', '击退目标，撞墙则眩晕。', 3),
(5, 'R', '终极时刻', 'VayneR', '提升攻击力并强化Q的隐身。', 4),
(6, '被动', '破敌禁法', 'Sylas_Passive', '施法后下次普攻对周围敌人造成额外伤害。', 0),
(6, 'Q', '锁链鞭击', 'SylasQ', '交叉锁链造成伤害并减速。', 1),
(6, 'W', '弑君突刺', 'SylasW', '突进并回复生命。', 2),
(6, 'E', '潜掠/强掳', 'SylasE', '突进并获得护盾，可再次施放拉向敌人。', 3),
(6, 'R', '其人之道', 'SylasR', '窃取敌方英雄的终极技能。', 4),
(7, '被动', '浪客之道', 'Yasuo_Passive', '暴击几率翻倍，移动积攒剑意护盾。', 0),
(7, 'Q', '斩钢闪', 'YasuoQ', '向前突刺，命中两次后可击飞。', 1),
(7, 'W', '风之障壁', 'YasuoW', '形成风墙阻挡敌方飞行道具。', 2),
(7, 'E', '踏前斩', 'YasuoE', '向目标敌人突进，可叠加层数。', 3),
(7, 'R', '狂风绝息斩', 'YasuoR', '对击飞目标释放，造成大量伤害并刷新护盾。', 4),
(8, '被动', '摄魂夺魄', 'Ahri_Passive', '技能命中积攒精华，满层后回复生命。', 0),
(8, 'Q', '欺诈宝珠', 'AhriQ', '宝珠往返造成魔法与真实伤害。', 1),
(8, 'W', '妖异狐火', 'AhriW', '释放狐火自动攻击附近敌人。', 2),
(8, 'E', '魅惑妖术', 'AhriE', '魅惑命中的敌人并使其走向阿狸。', 3),
(8, 'R', '灵魄突袭', 'AhriR', '多段冲刺并对附近敌人造成伤害。', 4),
(9, '被动', '疾风骤雨', 'LeeSin_Passive', '施法后两次普攻获得攻速并回复能量。', 0),
(9, 'Q', '天音波/回音击', 'LeeSinQ', '发出音波，命中后可突进追击。', 1),
(9, 'W', '金钟罩/铁布衫', 'LeeSinW', '冲向友军或眼位并获得护盾。', 2),
(9, 'E', '天雷破/摧筋断骨', 'LeeSinE', '震击地面减速并显露敌人。', 3),
(9, 'R', '猛龙摆尾', 'LeeSinR', '回旋踢击退目标，可踢飞多人。', 4),
(10, '被动', '影忍法！灭魂劫', 'Zed_Passive', '对低生命值目标普攻造成额外魔法伤害。', 0),
(10, 'Q', '影奥义！诸刃', 'ZedQ', '掷出手里剑，影分身也会同步释放。', 1),
(10, 'W', '影奥义！分身', 'ZedW', '释放影分身，可交换位置。', 2),
(10, 'E', '影奥义！鬼斩', 'ZedE', '旋转斩击减速敌人，影分身同步释放。', 3),
(10, 'R', '禁奥义！瞬狱影杀阵', 'ZedR', '标记目标，延迟后引爆造成大量伤害。', 4),
(11, '被动', '艾欧尼亚热诚', 'Irelia_Passive', '技能命中提升攻速，满层后普攻附带额外魔法伤害。', 0),
(11, 'Q', '利刃冲击', 'IreliaQ', '冲向目标并造成伤害，击杀刷新冷却。', 1),
(11, 'W', '距破之舞', 'IreliaW', '蓄力减伤，释放时造成伤害。', 2),
(11, 'E', '比翼双刃', 'IreliaE', '投掷两把刀片，交汇时眩晕敌人。', 3),
(11, 'R', '先锋之刃', 'IreliaR', '释放刀墙，穿过敌人造成伤害并缴械。', 4),
(12, '被动', '聚灵', 'Karma_Passive', '技能命中英雄减少R的冷却。', 0),
(12, 'Q', '心灵烈焰', 'KarmaQ', '发射灵光造成伤害并减速，R强化后爆炸。', 1),
(12, 'W', '坚定不移', 'KarmaW', '链接敌人造成伤害并回复生命，R强化后禁锢。', 2),
(12, 'E', '鼓舞', 'KarmaE', '为友军提供护盾和移速，R强化后群体护盾。', 3),
(12, 'R', '梵咒', 'KarmaR', '强化下一个基础技能。', 4),
(13, '被动', '出血', 'Darius_Passive', '普攻和技能使目标流血，叠满触发诺克萨斯之力。', 0),
(13, 'Q', '大杀四方', 'DariusQ', '旋转斧头，外圈命中造成更高伤害并回复生命。', 1),
(13, 'W', '致残打击', 'DariusW', '强化下次普攻，造成减速。', 2),
(13, 'E', '无情铁手', 'DariusE', '钩拉敌人并减速。', 3),
(13, 'R', '诺克萨斯断头台', 'DariusR', '跃起斩杀目标，击杀可刷新。', 4),
(14, '被动', '贪婪', 'Katarina_Passive', '击杀或助攻减少技能冷却。', 0),
(14, 'Q', '弹射之刃', 'KatarinaQ', '投掷匕首弹射并标记目标。', 1),
(14, 'W', '伺机待发', 'KatarinaW', '原地留下匕首并提升移速。', 2),
(14, 'E', '瞬步', 'KatarinaE', '闪烁到目标位置，可拾取匕首。', 3),
(14, 'R', '死亡莲华', 'KatarinaR', '旋转投掷大量匕首，对周围敌人造成重伤。', 4),
(15, '被动', '狂食鸦群', 'Swain_Passive', '收集魂屑永久提升生命值。', 0),
(15, 'Q', '解脱之触', 'SwainQ', '发射恶魔能量，近距离可多道命中。', 1),
(15, 'W', '帝国视界', 'SwainW', '远程创造恶魔之眼，造成伤害并减速。', 2),
(15, 'E', '永不复行', 'SwainE', '发射恶魔之爪，返回时禁锢敌人。', 3),
(15, 'R', '恶魔升华', 'SwainR', '变身恶魔，持续吸取周围敌人生命。', 4),
(16, '被动', '镜花水月', 'Leblanc_Passive', '低生命值时隐身并制造幻象。', 0),
(16, 'Q', '恶意魔印', 'LeblancQ', '标记目标，其他技能引爆造成额外伤害。', 1),
(16, 'W', '魔影迷踪', 'LeblancW', '位移并对区域造成伤害，可返回原位。', 2),
(16, 'E', '幻影锁链', 'LeblancE', '锁链命中后禁锢目标。', 3),
(16, 'R', '故技重施', 'LeblancR', '重复上一个技能并强化效果。', 4),
(17, '被动', '符文之刃', 'Riven_Passive', '技能后普攻附带额外伤害。', 0),
(17, 'Q', '折翼之舞', 'RivenQ', '三段位移斩击，第三段击飞。', 1),
(17, 'W', '震魂怒吼', 'RivenW', '眩晕周围敌人。', 2),
(17, 'E', '勇往直前', 'RivenE', '冲刺并获得护盾。', 3),
(17, 'R', '放逐之锋', 'RivenR', '重铸断剑，提升攻击并释放疾风斩。', 4),
(18, '被动', '黑暗起兮', 'Mordekaiser_Passive', '技能命中三次后触发光环持续伤害。', 0),
(18, 'Q', '破灭之锤', 'MordekaiserQ', '猛砸地面，孤立目标受到更高伤害。', 1),
(18, 'W', '不坏之身', 'MordekaiserW', '储存伤害转化为护盾或生命。', 2),
(18, 'E', '断魂一扼', 'MordekaiserE', '拉拽敌人。', 3),
(18, 'R', '轮回绝境', 'MordekaiserR', '将目标拖入冥界单挑。', 4),
(19, '被动', '罪恶快感', 'Jinx_Passive', '击杀或摧毁防御塔后大幅提升移速和攻速。', 0),
(19, 'Q', '枪炮交响曲', 'JinxQ', '切换机枪与火箭发射器。', 1),
(19, 'W', '震荡电磁波', 'JinxW', '发射电磁波造成伤害并减速。', 2),
(19, 'E', '嚼火者手雷', 'JinxE', '布置手雷陷阱，禁锢敌人。', 3),
(19, 'R', '超究极死神飞弹', 'JinxR', '全球飞弹，飞行距离越远伤害越高。', 4),
(20, '被动', 'Z型驱动共振', 'Ekko_Passive', '对同一目标第三次攻击造成额外伤害并加速。', 0),
(20, 'Q', '时间卷曲器', 'EkkoQ', '投掷装置，往返造成伤害并减速。', 1),
(20, 'W', '时光交错', 'EkkoW', '创造力场，进入后获得护盾并眩晕敌人。', 2),
(20, 'E', '相位俯冲', 'EkkoE', '冲刺并强化下次普攻。', 3),
(20, 'R', '时空断裂', 'EkkoR', '回到数秒前的位置并回复生命。', 4),
(21, '被动', '法力屏障', 'Blitzcrank_Passive', '低生命值时获得基于法力值的护盾。', 0),
(21, 'Q', '火箭抓取', 'BlitzcrankQ', '钩爪命中第一个敌人并拉向自己。', 1),
(21, 'W', '过载运转', 'BlitzcrankW', '大幅提升移速和攻速。', 2),
(21, 'E', '能量铁拳', 'BlitzcrankE', '强化下次普攻击飞目标。', 3),
(21, 'R', '静电力场', 'BlitzcrankR', '被动闪电伤害，主动沉默并造成伤害。', 4),
(22, '被动', '剧毒冲流', 'Singed_Passive', '经过友军或敌人时获得移速加成。', 0),
(22, 'Q', '剧毒踪迹', 'SingedQ', '留下毒雾持续伤害敌人。', 1),
(22, 'W', '强力粘胶', 'SingedW', '投掷粘胶减速敌人。', 2),
(22, 'E', '过肩摔', 'SingedE', '将目标摔向身后。', 3),
(22, 'R', '疯狂药剂', 'SingedR', '提升法强、护甲、魔抗、移速和回复。', 4),
(23, '被动', '光荣进化', 'Viktor_Passive', '收集海克斯碎片升级基础技能。', 0),
(23, 'Q', '虹吸能量', 'ViktorQ', '获得护盾并强化下次普攻。', 1),
(23, 'W', '重力场', 'ViktorW', '部署重力场，眩晕停留的敌人。', 2),
(23, 'E', '死亡射线', 'ViktorE', '发射激光，可切割战场。', 3),
(23, 'R', '混乱风暴', 'ViktorR', '召唤持续伤害的风暴，可升级为移动版。', 4),
(24, '被动', '肾上腺激素', 'DrMundo_Passive', '免疫一次控制并回复生命。', 0),
(24, 'Q', '病毒屠刀', 'DrMundoQ', '投掷屠刀造成基于目标最大生命值的伤害。', 1),
(24, 'W', '电击疗法', 'DrMundoW', '对周围敌人造成持续伤害并回复生命。', 2),
(24, 'E', '大力行医', 'DrMundoE', '强化普攻并根据已损失生命值提升攻击力。', 3),
(24, 'R', '极限剂量', 'DrMundoR', '大幅提升生命回复和移速。', 4),
(25, '被动', '日光', 'Leona_Passive', '技能命中的敌人被友军攻击时受到额外伤害。', 0),
(25, 'Q', '破晓之盾', 'LeonaQ', '强化下次普攻，眩晕目标。', 1),
(25, 'W', '日蚀', 'LeonaW', '获得护盾和双抗。', 2),
(25, 'E', '天顶之刃', 'LeonaE', '投掷剑刃并冲向最后命中的敌人。', 3),
(25, 'R', '太阳耀斑', 'LeonaR', '召唤太阳耀斑，眩晕并减速区域敌人。', 4),
(26, '被动', '矢志不退', 'Pantheon_Passive', '普攻和技能积攒层数，强化下一个技能。', 0),
(26, 'Q', '贯星长枪', 'PantheonQ', '突刺或投掷长枪。', 1),
(26, 'W', '斗盾跃击', 'PantheonW', '跃向目标并眩晕。', 2),
(26, 'E', '神佑枪阵', 'PantheonE', '架起盾牌格挡前方伤害。', 3),
(26, 'R', '大荒星陨', 'PantheonR', '跃向空中后砸向目标区域。', 4),
(27, '被动', '月银之刃', 'Diana_Passive', '施法后攻速提升，每第三次攻击造成额外魔法伤害。', 0),
(27, 'Q', '月神冲刺', 'DianaQ', '释放月刃，命中后刷新E的冷却。', 1),
(27, 'W', '苍白之瀑', 'DianaW', '获得护盾并召唤三颗法球。', 2),
(27, 'E', '月神冲刺', 'DianaE', '冲向目标并造成伤害。', 3),
(27, 'R', '月之降临', 'DianaR', '拉拽周围敌人并造成伤害。', 4),
(28, '被动', '强振脉动', 'Taric_Passive', '施法后两次普攻造成额外伤害并减少冷却。', 0),
(28, 'Q', '星光之触', 'TaricQ', '消耗充能回复友军生命。', 1),
(28, 'W', '坚毅堡垒', 'TaricW', '与友军建立链接，共享护盾和技能。', 2),
(28, 'E', '炫光', 'TaricE', '发射星光，眩晕命中的敌人。', 3),
(28, 'R', '宇宙之辉', 'TaricR', '延迟后使周围友军短暂无敌。', 4),
(29, '被动', '烟火四射', 'Zoe_Passive', '施法后下次普攻造成额外魔法伤害。', 0),
(29, 'Q', '飞星乱入', 'ZoeQ', '发射飞星，可再次施放改变方向。', 1),
(29, 'W', '窃法巧手', 'ZoeW', '拾取敌方召唤师技能或物品主动效果。', 2),
(29, 'E', '催眠气泡', 'ZoeE', '投掷气泡，命中后使敌人沉睡。', 3),
(29, 'R', '折返跃迁', 'ZoeR', '短暂传送并返回原位。', 4),
(30, '被动', '拯救', 'Soraka_Passive', '向低生命值友军移动时获得移速。', 0),
(30, 'Q', '流星坠落', 'SorakaQ', '召唤流星造成伤害并回复生命。', 1),
(30, 'W', '星之灌注', 'SorakaW', '消耗自身生命为友军回复生命。', 2),
(30, 'E', '星体结界', 'SorakaE', '创造沉默区域。', 3),
(30, 'R', '祈愿', 'SorakaR', '为全地图友军回复生命。', 4),
(31, '被动', '恕瑞玛的传承', 'Azir_Passive', '在防御塔废墟上召唤太阳圆盘。', 0),
(31, 'Q', '狂沙猛攻', 'AzirQ', '命令沙兵冲锋并造成伤害。', 1),
(31, 'W', '沙兵现身', 'AzirW', '召唤沙兵代替阿兹尔攻击。', 2),
(31, 'E', '流沙移形', 'AzirE', '冲向沙兵并获得护盾。', 3),
(31, 'R', '禁军之墙', 'AzirR', '召唤人墙推开敌人。', 4),
(32, '被动', '怒之领域', 'Renekton_Passive', '积攒怒气强化技能。', 0),
(32, 'Q', '暴君狂击', 'RenektonQ', '旋转斩击并回复生命。', 1),
(32, 'W', '冷酷捕猎', 'RenektonW', '连击并眩晕目标。', 2),
(32, 'E', '横冲直撞', 'RenektonE', '冲刺并削减护甲。', 3),
(32, 'R', '终极统治', 'RenektonR', '获得生命值和怒气，持续伤害周围敌人。', 4),
(33, '被动', '吞噬灵魂', 'Nasus_Passive', '普攻回复生命。', 0),
(33, 'Q', '汲魂痛击', 'NasusQ', '强化下次普攻，击杀永久提升伤害。', 1),
(33, 'W', '枯萎', 'NasusW', '减速并降低敌人攻速。', 2),
(33, 'E', '灵魂烈焰', 'NasusE', '创造灼烧区域并削减护甲。', 3),
(33, 'R', '死神降临', 'NasusR', '获得生命值和双抗，对周围敌人造成百分比伤害。', 4),
(34, '被动', '敏锐疾行', 'Sivir_Passive', '普攻命中敌方英雄后获得移速。', 0),
(34, 'Q', '回旋之刃', 'SivirQ', '投掷回旋镖，往返造成伤害。', 1),
(34, 'W', '弹射', 'SivirW', '强化下次普攻并弹射周围敌人。', 2),
(34, 'E', '法术护盾', 'SivirE', '格挡一次敌方技能并回复法力。', 3),
(34, 'R', '狩猎', 'SivirR', '提升周围友军移速和攻速。', 4),
(35, '被动', '浮石冲', 'Taliyah_Passive', '靠近墙体时获得移速。', 0),
(35, 'Q', '石穿', 'TaliyahQ', '向目标方向持续投掷岩石。', 1),
(35, 'W', '岩突', 'TaliyahW', '将敌人推向指定方向。', 2),
(35, 'E', '撒石阵', 'TaliyahE', '布置石阵，敌人突进时触发伤害。', 3),
(35, 'R', '墙幔', 'TaliyahR', '创造一道横跨地图的岩墙。', 4),
(36, '被动', '法力澎湃', 'Xerath_Passive', '普攻回复法力。', 0),
(36, 'Q', '奥能脉冲', 'XerathQ', '蓄力发射远程能量脉冲。', 1),
(36, 'W', '毁灭之眼', 'XerathW', '召唤能量陨石，中心区域伤害更高。', 2),
(36, 'E', '冲击法球', 'XerathE', '发射法球，眩晕命中的敌人。', 3),
(36, 'R', '奥术仪式', 'XerathR', '进入超然状态，发射多枚远程炮击。', 4);

INSERT INTO guides (title, content, champion_id, author_id, status, reject_reason, reviewer_id, created_at, updated_at, submitted_at, reviewed_at) VALUES
('上单盖伦对线细节与团战思路', '盖伦的核心在于 Q 技能的沉默窗口与 E 技能的持续换血。对线期优先用 Q 接近后接 E 消耗，再用 W 减伤抗住对手反打；六级后注意保留 R 技能斩杀低血量目标。团战中不要第一时间进场，等对手控制技能交出后再从侧翼切入，优先沉默敌方后排或保护己方输出。', 1, 2, 'APPROVED', NULL, 1, '2026-12-02 10:00:00', '2026-12-02 10:00:00', '2026-12-02 10:30:00', '2026-12-02 11:00:00'),
('亚索风墙使用与对线消耗技巧', '风墙是亚索最关键的生存技能，建议保留给敌方关键飞行技能，而不是用来清兵。对线时利用小兵作为 E 技能跳板积攒剑意，Q 技能第三段配合闪现可以打出出其不意的击飞。团战前先叠满剑意护盾，再寻找机会切入，切忌在没有风墙时正面承受集火。', 7, 2, 'APPROVED', NULL, 1, '2026-12-03 14:00:00', '2026-12-03 14:00:00', '2026-12-03 14:20:00', '2026-12-03 15:00:00'),
('金克丝团战站位与输出节奏', '金克丝前期以稳健发育为主，利用 Q 技能机枪形态补刀，拥有被动后再参与小规模团战。团战开启后先用 W 技能远程减速，E 技能手雷限制突进，待敌方关键控制交出后切换到火箭形态进行范围输出。只要拿到击杀或助攻触发罪恶快感，就可以大胆追击收割。', 19, 2, 'APPROVED', NULL, 1, '2026-12-04 09:30:00', '2026-12-04 09:30:00', '2026-12-04 10:00:00', '2026-12-04 11:00:00'),
('盲僧前期节奏与回旋踢入门', '盲僧的强势期在前十五分钟。开局规划好野区路线，利用 Q 技能位移快速刷野，三级后寻找线上机会。回旋踢的基础连招是 Q 命中目标后利用眼位或闪现绕到身后，再用 R 技能将目标踢回己方阵型。Gank 时优先帮助有控制或爆发伤害的队友。', 9, 2, 'APPROVED', NULL, 1, '2026-12-05 16:00:00', '2026-12-05 16:00:00', '2026-12-05 16:30:00', '2026-12-05 17:00:00'),
('拉克丝辅助出装与技能连招', '拉克丝辅助的核心是 Q 技能的命中率。对线期可以用 E 技能减速封走位，再预判 Q 技能禁锢，配合 ADC 打出一套消耗。团战中注意站位，W 技能给前排提供护盾，E 技能优先覆盖敌方后排，R 技能可用于远距离收割或压低血线。', 2, 2, 'PENDING', NULL, NULL, '2026-12-06 18:00:00', '2026-12-06 18:00:00', '2026-12-06 18:10:00', NULL),
('艾克打野路线草稿', '艾克打野需要合理规划前期的刷野路线，利用 W 技能护盾减少损耗。三分钟后可以考虑入侵敌方野区或寻找线上机会，R 技能既能回血也能重置位置，是反打和撤退的关键。后续补充具体路线与符文选择。', 20, 2, 'DRAFT', NULL, NULL, '2026-12-07 20:00:00', '2026-12-07 20:00:00', NULL, NULL);

INSERT INTO favorites (user_id, champion_id, created_at) VALUES
(2, 1, '2026-12-02 12:00:00'),
(2, 7, '2026-12-03 12:00:00'),
(2, 19, '2026-12-04 12:00:00');

-- 初始化完成
