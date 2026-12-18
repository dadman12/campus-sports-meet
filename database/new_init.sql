CREATE DATABASE sports_meet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sports_meet;

-- 用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码哈希值',
    role ENUM('admin', 'judge', 'athlete') NOT NULL COMMENT '用户角色：管理员、裁判、运动员',
    student VARCHAR(50) UNIQUE COMMENT '学号',
    name VARCHAR(200) NOT NULL COMMENT '姓名',
    gender ENUM('male', 'female') COMMENT '性别',
    college VARCHAR(200) COMMENT '学院',
    contact VARCHAR(200) COMMENT '联系方式',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='用户表';

-- 运动会表
CREATE TABLE sports_meets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '运动会ID',
    name VARCHAR(255) NOT NULL COMMENT '运动会名称',
    description TEXT COMMENT '运动会描述',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status ENUM('upcoming', 'registering', 'ongoing', 'finished') DEFAULT 'upcoming' COMMENT '状态：即将到来、报名中、进行中、已结束',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='运动会表';

-- 赛事类型表
CREATE TABLE event_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '赛事类型ID',
    name VARCHAR(50) NOT NULL COMMENT '类型名称',
    description VARCHAR(200) COMMENT '描述',
    sort_order INT COMMENT '排序',
    status BOOLEAN DEFAULT TRUE COMMENT '状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='赛事类型表';

-- 比赛项目表
CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '项目ID',
    judge_id BIGINT NULL,
    meet_id BIGINT NOT NULL COMMENT '运动会ID',
    event_type_id BIGINT NOT NULL COMMENT '赛事类型ID',
    name VARCHAR(255) NOT NULL COMMENT '项目名称',
    type ENUM('individual', 'team') NOT NULL DEFAULT 'individual' COMMENT '项目类型：个人、团队',
    gender_limit ENUM('male', 'female', 'both') DEFAULT 'both' COMMENT '性别限制：男、女、不限',
    max_participants INT DEFAULT 0 COMMENT '最大参与人数',
    rules TEXT COMMENT '比赛规则',
    event_time DATETIME COMMENT '比赛时间',
    registration_end DATETIME COMMENT '报名截止时间',
    location VARCHAR(255) COMMENT '比赛地点',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (judge_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (meet_id) REFERENCES sports_meets(id) ON DELETE CASCADE,
    FOREIGN KEY (event_type_id) REFERENCES event_types(id) ON DELETE CASCADE
) COMMENT='比赛项目表';

-- 团队表
CREATE TABLE teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '团队ID',
    name VARCHAR(255) NOT NULL COMMENT '团队名称',
    event_id BIGINT NOT NULL COMMENT '项目ID',
    leader_id BIGINT COMMENT '队长ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (leader_id) REFERENCES users(id) ON DELETE SET NULL
) COMMENT='团队表';

-- 报名表
CREATE TABLE registrations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '报名ID',
    event_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING' COMMENT '状态：待审核、已通过、已拒绝',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_registration (event_id, user_id)
) COMMENT='报名表';

-- 成绩表
CREATE TABLE results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成绩ID',
    registration_id BIGINT NOT NULL COMMENT '报名ID',
    judge_id BIGINT NOT NULL COMMENT '裁判ID',
    performance VARCHAR(100) COMMENT '成绩表现',
    `rank` INT COMMENT '排名',
    score INT DEFAULT 0 COMMENT '得分',
    round ENUM('preliminary', 'final') DEFAULT 'preliminary' COMMENT '轮次：预赛、决赛',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (registration_id) REFERENCES registrations(id) ON DELETE CASCADE,
    FOREIGN KEY (judge_id) REFERENCES users(id) ON DELETE CASCADE
) COMMENT='成绩表';

-- 插入初始数据
-- 管理员账户
INSERT INTO users (username, password, role, name, gender, college, contact) VALUES
('admin', 'c796e281dbdb37e228c4beb249cd0bec60ac49020fadacae7e912883d7565774839bf21ea592c63cfc7a8fcde6b2c446', 'admin', 'admin', 'male', 'IT', '00000000000');

-- 裁判账户
INSERT INTO users (username, password, role, student, name, gender, college, contact) VALUES
('judge1', '9f9e018b7a4c9fb4a3f67060f7b1242389386b0fe95937a2eda97b2ee1724403857094b3b56acde8f363fcc0fa275d19', 'judge', 'T001', 'Judge1', 'male', 'PE', '00000000000'),
('judge2', '072989b37bddbe0f0c9e73225de989a77de45db5868711a95849ccb629cb6339da4968ee5013b326ce5c55a46736faae', 'judge', 'T002', 'Judge2', 'female', 'PE', '00000000000');

-- 运动员账户
INSERT INTO users (username, password, role, student, name, gender, college, contact) VALUES
('athlete1', '52ee5f720e9e4c1687baffe665ff8f96e03b3371db158b4161de118be6c5057b6e6fd43cb328cb24dc3f7b4ff96d75b3', 'athlete', '2021001', 'Li Ming', 'male', 'CS', '00000000000'),
('athlete2', 'a916509d210009a9b7b64c5ff6f8ab95cf2c5b6a99de87d7439b17aa10e2d9ef6d9110dc2f44263b442c7acde0e4e729', 'athlete', '2021002', 'Wang Fang', 'female', 'SE', '00000000000'),
('athlete3', '857a5a65a87a647601a44258cd9f04d751c87fa2facbf75769e30f77b68c4d3ad7d8ae78a9520d71047129fd3ea66600', 'athlete', '2021003', 'Zhang Wei', 'male', 'EE', '00000000000'),
('athlete4', 'beaa87b197131b656b76d8aa65d2b60c22bae869e490a8e5c36a8b084a5f7979a9d50b0b2bfa059eb80e27a760ea4d69', 'athlete', '2021004', 'Liu Jing', 'female', 'MGT', '00000000000'),
('athlete5', '9042f49688a876a1ab5dfdcb33505fa3365def8061be5653ff08dbd2acebe2735ad80ee65b942bcd60108a3121dcb539', 'athlete', '2021005', 'Chen Qiang', 'male', 'ME', '00000000000'),
('athlete6', '97016d4ba971b25f306a92595b173cfdfce5c7c3d9032ef3692efbd9635c49db6f1f7def493ce2216b77869f17cd3d6d', 'athlete', '2021006', 'Zhao Min', 'female', 'FL', '00000000000'),
('athlete7', 'e23c96f7b443f1c8fd5b6c023a0653685fc30f14186e3f40595680c4d4afbaf0fc5e210d7fff681105c7604f29c5f05f', 'athlete', '2021007', 'Sun Tao', 'male', 'PHY', '00000000000'),
('athlete8', 'd52165b294c262571ee48f39f2f23595eed5e4f07254d5066c0fd9a531e62eddced881f40a059a2cc9ea2f860d29e4c8', 'athlete', '2021008', 'Zhou Ting', 'female', 'CHEM', '00000000000');

-- 插入赛事类型数据
INSERT INTO event_types (name, description, sort_order, status) VALUES
('田径', '跑步、跳远、跳高、铅球等传统田径项目', 1, TRUE),
('球类', '篮球、足球、排球、羽毛球、网球等球类项目', 2, TRUE),
('游泳', '自由泳、蛙泳、蝶泳、仰泳等游泳项目', 3, TRUE),
('其他', '其他类型的体育项目', 4, TRUE);

-- 插入运动会数据
INSERT INTO sports_meets (name, description, start_time, end_time, status) VALUES
('2024 Spring Sports', 'Annual spring track and field meet', '2024-04-15 09:00:00', '2024-04-17 18:00:00', 'registering'),
('2024 Autumn Sports', 'Annual autumn comprehensive sports', '2024-10-10 09:00:00', '2024-10-12 18:00:00', 'upcoming');

-- 插入比赛项目数据
INSERT INTO events (meet_id, event_type_id, name, type, gender_limit, max_participants, rules) VALUES
(1, 1, '100m Sprint Male', 'individual', 'male', 50, 'Standard track rules, prelims + finals'),
(1, 1, '100m Sprint Female', 'individual', 'female', 40, 'Standard track rules, prelims + finals'),
(1, 1, '4x100m Relay Male', 'team', 'male', 64, '4-person team, standard relay rules'),
(1, 1, '4x100m Relay Female', 'team', 'female', 48, '4-person team, standard relay rules'),
(1, 1, 'Long Jump', 'individual', 'both', 60, '3 attempts, best result counts'),
(1, 1, 'Shot Put', 'individual', 'both', 40, '3 attempts, best result counts'),
(1, 2, 'Basketball', 'team', 'both', 80, '5-person team, standard rules'),
(1, 2, 'Table Tennis Singles', 'individual', 'both', 32, 'Single elimination tournament');

-- 插入一些报名数据
INSERT INTO registrations (event_id, user_id, status) VALUES
(1, 4, 'APPROVED'), -- Li Ming registered for 100m male
(2, 5, 'APPROVED'), -- Wang Fang registered for 100m female
(5, 4, 'APPROVED'), -- Li Ming registered for long jump
(5, 5, 'APPROVED'), -- Wang Fang registered for long jump
(6, 8, 'PENDING'), -- Chen Qiang registered for shot put
(7, 9, 'APPROVED'); -- Zhao Min registered for basketball

-- 插入一些成绩数据
INSERT INTO results (registration_id, judge_id, performance, `rank`, score, round) VALUES
(1, 2, '11.32s', 1, 10, 'final'),
(2, 3, '12.45s', 2, 8, 'final'),
(3, 2, '6.85m', 1, 10, 'final'),
(4, 3, '5.92m', 3, 6, 'final');