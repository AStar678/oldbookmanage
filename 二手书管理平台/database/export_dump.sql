-- MySQL dump 10.13  Distrib 9.3.0, for macos15.2 (arm64)
--
-- Host: localhost    Database: secondhand_book
-- ------------------------------------------------------
-- Server version	9.3.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `secondhand_book`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `secondhand_book` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `secondhand_book`;

--
-- Table structure for table `agent`
--

DROP TABLE IF EXISTS `agent`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agent` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '代理名称',
  `contact` varchar(50) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `remark` text COMMENT '备注',
  `status` tinyint DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='代理表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agent`
--

LOCK TABLES `agent` WRITE;
/*!40000 ALTER TABLE `agent` DISABLE KEYS */;
INSERT INTO `agent` VALUES (2,'博库书城回收部','陈经理','13900002002','杭州市西湖区文二路38号','量大优惠',1,'2026-06-04 11:25:00','2026-06-04 11:25:00'),(3,'学府旧书店','黄先生','13900002003','南京市鼓楼区汉口路22号','高校周边收书',1,'2026-06-04 11:25:00','2026-06-04 11:25:00'),(4,'知行图书批发','周女士','13900002004','成都市武侯区一环路南一段','主做教辅类',1,'2026-06-04 11:25:00','2026-06-04 11:25:00'),(5,'墨香阁','吴老板','13900002005','上海市杨浦区国定路','文学类为主',0,'2026-06-04 11:25:00','2026-06-04 11:25:00');
/*!40000 ALTER TABLE `agent` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `book_info`
--

DROP TABLE IF EXISTS `book_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `book_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `isbn` varchar(20) DEFAULT NULL COMMENT 'ISBN号',
  `title` varchar(200) NOT NULL COMMENT '书名',
  `author` varchar(100) DEFAULT NULL COMMENT '作者',
  `publisher` varchar(100) DEFAULT NULL COMMENT '出版社',
  `category` varchar(50) DEFAULT NULL COMMENT '分类',
  `purchase_price` decimal(10,2) DEFAULT '0.00' COMMENT '收购价',
  `sale_price` decimal(10,2) DEFAULT '0.00' COMMENT '出售价',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_isbn` (`isbn`),
  KEY `idx_title` (`title`)
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='书籍信息及价格配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `book_info`
--

LOCK TABLES `book_info` WRITE;
/*!40000 ALTER TABLE `book_info` DISABLE KEYS */;
INSERT INTO `book_info` VALUES (1,'9787544291163','百年孤独','加西亚·马尔克斯','南海出版公司','文学',8.00,25.00,'经典名著','2026-06-04 11:25:00','2026-06-04 11:25:00'),(2,'9787020002207','红楼梦','曹雪芹','人民文学出版社','文学',10.00,35.00,'四大名著','2026-06-04 11:25:00','2026-06-04 11:25:00'),(3,'9787506365631','活着','余华','作家出版社','文学',6.00,20.00,'畅销书','2026-06-04 11:25:00','2026-06-04 11:25:00'),(4,'9787532765929','追风筝的人','卡勒德·胡赛尼','上海译文出版社','文学',7.00,22.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(5,'9787111632847','Java核心技术 卷I','Cay S. Horstmann','机械工业出版社','计算机',15.00,59.00,'第11版','2026-06-04 11:25:00','2026-06-04 11:25:00'),(6,'9787115546081','算法导论','Thomas H.Cormen','机械工业出版社','计算机',20.00,79.00,'经典教材','2026-06-04 11:25:00','2026-06-04 11:25:00'),(7,'9787115472588','深入理解计算机系统','Randal E.Bryant','机械工业出版社','计算机',18.00,69.00,'CSAPP','2026-06-04 11:25:00','2026-06-04 11:25:00'),(8,'9787115428028','Spring实战','Craig Walls','人民邮电出版社','计算机',12.00,45.00,'第5版','2026-06-04 11:25:00','2026-06-04 11:25:00'),(9,'9787508617350','经济学原理：微观经济学','N.Gregory Mankiw','北京大学出版社','经管',22.00,88.00,'第8版','2026-06-04 11:25:00','2026-06-04 11:25:00'),(10,'9787111568372','卓有成效的管理者','彼得·德鲁克','机械工业出版社','经管',10.00,35.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(11,'9787562849063','高等数学（第七版）上册','同济大学数学系','高等教育出版社','教辅',8.00,25.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(12,'9787562849070','高等数学（第七版）下册','同济大学数学系','高等教育出版社','教辅',8.00,25.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(13,'9787563523798','大学英语综合教程1','李荫华','上海外语教育出版社','教辅',5.00,18.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(14,'9787208061644','万历十五年','黄仁宇','上海三联书店','历史',8.00,28.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(15,'9787532766339','解忧杂货店','东野圭吾','南海出版公司','文学',7.00,22.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(16,'9787544253994','三体','刘慈欣','重庆出版社','科幻',12.00,38.00,'雨果奖获奖作品','2026-06-04 11:25:00','2026-06-04 11:25:00'),(17,'9787544270878','三体II：黑暗森林','刘慈欣','重庆出版社','科幻',12.00,38.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(18,'9787544270885','三体III：死神永生','刘慈欣','重庆出版社','科幻',12.00,38.00,'','2026-06-04 11:25:00','2026-06-04 11:25:00'),(19,'9787111610830','编译原理','Alfred V. Aho','机械工业出版社','计算机',55.00,65.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(20,'9787111599710','计算机网络：自顶向下方法','James F. Kurose','机械工业出版社','计算机',59.00,69.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(21,'9787111618294','设计模式：可复用面向对象软件的基础','Erich Gamma','机械工业出版社','计算机',45.00,55.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(22,'9787111602842','C程序设计语言','Brian W. Kernighan','机械工业出版社','计算机',35.00,45.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(23,'9787115465956','Python编程：从入门到实践','Eric Matthes','人民邮电出版社','计算机',49.00,59.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(24,'9787111539590','离散数学及其应用','Kenneth H. Rosen','机械工业出版社','数学',65.00,75.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(25,'9787040390360','概率论与数理统计','盛骤','高等教育出版社','数学',32.00,38.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(26,'9787115403445','线性代数','同济大学数学系','高等教育出版社','数学',28.00,32.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(27,'9787560537177','信号与系统','Alan V. Oppenheim','电子工业出版社','电子',69.00,79.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(28,'9787121396809','数字信号处理','John G. Proakis','电子工业出版社','电子',72.00,82.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(29,'9787111464297','数据库系统概念','Abraham Silberschatz','机械工业出版社','计算机',59.00,69.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(30,'9787111558249','软件工程：实践者的研究方法','Roger S. Pressman','机械工业出版社','计算机',65.00,75.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(31,'9787111560036','计算机组成与设计：硬件/软件接口','David A. Patterson','机械工业出版社','计算机',79.00,89.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(32,'9787302474180','人工智能：一种现代方法','Stuart Russell','清华大学出版社','人工智能',98.00,108.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(33,'9787543220539','微观经济学：现代观点','Hal R. Varian','格致出版社','经济',55.00,65.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(34,'9787300255781','宏观经济学','N.Gregory Mankiw','中国人民大学出版社','经济',52.00,62.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(35,'9787300284262','组织行为学','Stephen P. Robbins','中国人民大学出版社','管理',58.00,68.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(36,'9787302471592','市场营销原理','Philip Kotler','清华大学出版社','管理',55.00,65.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(37,'9787560013497','新概念英语3','L.G. Alexander','外语教学与研究出版社','英语',25.00,30.00,NULL,'2026-06-04 12:20:21','2026-06-04 12:20:21'),(38,'','C++程序设计','','','',39.00,0.00,NULL,'2026-06-04 20:58:15','2026-06-04 20:58:15');
/*!40000 ALTER TABLE `book_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `college`
--

DROP TABLE IF EXISTS `college`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `college` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '学院名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学院表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `college`
--

LOCK TABLES `college` WRITE;
/*!40000 ALTER TABLE `college` DISABLE KEYS */;
INSERT INTO `college` VALUES (1,'计算机科学与技术学院','2026-06-04 11:37:46'),(2,'电子信息工程学院','2026-06-04 11:37:46'),(3,'数学与统计学院','2026-06-04 11:37:46'),(4,'经济管理学院','2026-06-04 11:37:46'),(5,'外国语学院','2026-06-04 11:37:46'),(6,'马克思主义学院','2026-06-04 11:37:46');
/*!40000 ALTER TABLE `college` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course`
--

DROP TABLE IF EXISTS `course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(200) NOT NULL COMMENT '课程名称',
  `major_id` bigint NOT NULL COMMENT '所属专业ID',
  `teacher` varchar(50) DEFAULT NULL COMMENT '任课教师',
  `semester` varchar(20) DEFAULT NULL COMMENT '学期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_major` (`major_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course`
--

LOCK TABLES `course` WRITE;
/*!40000 ALTER TABLE `course` DISABLE KEYS */;
INSERT INTO `course` VALUES (1,'Java程序设计',1,'王教授','2025-2026-1','2026-06-04 11:37:46'),(2,'数据结构与算法',1,'李教授','2025-2026-1','2026-06-04 11:37:46'),(3,'计算机组成原理',1,'张教授','2025-2026-2','2026-06-04 11:37:46'),(4,'操作系统',1,'刘教授','2025-2026-2','2026-06-04 11:37:46'),(5,'软件工程导论',2,'陈教授','2025-2026-1','2026-06-04 11:37:46'),(6,'数据库原理',2,'杨教授','2025-2026-1','2026-06-04 11:37:46'),(7,'机器学习',3,'周教授','2025-2026-2','2026-06-04 11:37:46'),(8,'信号与系统',4,'赵教授','2025-2026-1','2026-06-04 11:37:46'),(9,'数字信号处理',5,'钱教授','2025-2026-2','2026-06-04 11:37:46'),(10,'高等数学A',6,'孙教授','2025-2026-1','2026-06-04 11:37:46'),(11,'线性代数',6,'吴教授','2025-2026-1','2026-06-04 11:37:46'),(12,'概率论与数理统计',7,'郑教授','2025-2026-2','2026-06-04 11:37:46'),(13,'管理学原理',8,'冯教授','2025-2026-1','2026-06-04 11:37:46'),(14,'微观经济学',9,'蒋教授','2025-2026-1','2026-06-04 11:37:46'),(15,'大学英语综合教程',10,'韩教授','2025-2026-1','2026-06-04 11:37:46');
/*!40000 ALTER TABLE `course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `course_book`
--

DROP TABLE IF EXISTS `course_book`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `course_book` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `book_info_id` bigint NOT NULL COMMENT '书籍信息ID',
  `is_required` tinyint DEFAULT '1' COMMENT '是否必修教材: 1-是 0-否',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_book` (`course_id`,`book_info_id`),
  KEY `idx_course` (`course_id`),
  KEY `idx_book` (`book_info_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程教材关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `course_book`
--

LOCK TABLES `course_book` WRITE;
/*!40000 ALTER TABLE `course_book` DISABLE KEYS */;
INSERT INTO `course_book` VALUES (1,1,5,1,'2026-06-04 11:37:46'),(2,1,8,1,'2026-06-04 11:37:46'),(3,2,6,1,'2026-06-04 11:37:46'),(4,4,7,1,'2026-06-04 11:37:46'),(5,6,6,1,'2026-06-04 11:37:46'),(6,7,7,1,'2026-06-04 11:37:46'),(7,10,11,1,'2026-06-04 11:37:46'),(8,10,12,1,'2026-06-04 11:37:46'),(9,11,11,0,'2026-06-04 11:37:46'),(10,15,13,1,'2026-06-04 11:37:46'),(11,2,5,0,'2026-06-04 11:37:46'),(12,13,10,1,'2026-06-04 11:37:46'),(13,3,31,1,'2026-06-04 12:20:21'),(14,5,30,1,'2026-06-04 12:20:21'),(15,5,21,0,'2026-06-04 12:20:21'),(16,6,29,1,'2026-06-04 12:20:21'),(17,7,32,1,'2026-06-04 12:20:21'),(18,8,27,1,'2026-06-04 12:20:21'),(19,9,28,1,'2026-06-04 12:20:21'),(20,11,26,1,'2026-06-04 12:20:21'),(21,12,25,1,'2026-06-04 12:20:21'),(22,13,34,0,'2026-06-04 12:20:21'),(23,13,35,0,'2026-06-04 12:20:21'),(24,14,33,1,'2026-06-04 12:20:21'),(25,15,36,0,'2026-06-04 12:20:21');
/*!40000 ALTER TABLE `course_book` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exchange_record`
--

DROP TABLE IF EXISTS `exchange_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exchange_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '关联原订单ID',
  `old_inventory_id` bigint DEFAULT NULL COMMENT '退回的旧书库存ID',
  `new_inventory_id` bigint DEFAULT NULL COMMENT '换出的新书库存ID',
  `reason` varchar(255) DEFAULT NULL COMMENT '换货原因',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-待处理, 1-已完成',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='换货记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exchange_record`
--

LOCK TABLES `exchange_record` WRITE;
/*!40000 ALTER TABLE `exchange_record` DISABLE KEYS */;
INSERT INTO `exchange_record` VALUES (1,1,24,16,'原书缺页，换货',1,'2026-06-04 11:25:00','2026-06-04 11:25:00'),(2,5,16,12,'高数上册有污渍，换新',1,'2026-06-04 11:25:00','2026-06-04 11:25:00');
/*!40000 ALTER TABLE `exchange_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` varchar(50) NOT NULL COMMENT '识别码: 仓库-货架-编号',
  `book_info_id` bigint NOT NULL COMMENT '关联书籍信息ID',
  `agent_id` bigint DEFAULT NULL COMMENT '关联代理ID',
  `recycle_request_id` bigint DEFAULT NULL COMMENT '关联回收申请ID',
  `quality` tinyint NOT NULL COMMENT '品质: 1-优, 2-良, 3-一般',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-在库, 1-已上架, 2-已售出, 3-已退货',
  `cost` decimal(10,2) DEFAULT '0.00' COMMENT '成本/收购价',
  `sale_price` decimal(10,2) DEFAULT '0.00' COMMENT '实际销售价',
  `warehouse_code` varchar(20) DEFAULT NULL COMMENT '仓库编码',
  `shelf_code` varchar(20) DEFAULT NULL COMMENT '货架编码',
  `location` varchar(100) DEFAULT NULL COMMENT '位置描述',
  `creator_id` bigint DEFAULT NULL COMMENT '录入人ID',
  `remark` text COMMENT '内容标注/备注',
  `inbound_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  KEY `idx_code` (`code`),
  KEY `idx_book` (`book_info_id`),
  KEY `idx_status` (`status`),
  KEY `idx_quality` (`quality`),
  KEY `idx_agent` (`agent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
INSERT INTO `inventory` VALUES (1,'A-01-0001',1,1,NULL,1,2,8.00,25.00,'A','01',NULL,1,'品相完好','2026-05-20 10:30:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(2,'A-01-0002',1,1,NULL,2,0,6.00,20.00,'A','01',NULL,2,'封面有折痕','2026-05-21 14:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(3,'A-01-0003',2,2,NULL,1,1,10.00,35.00,'A','01',NULL,1,'','2026-05-22 09:15:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(4,'A-01-0004',3,3,NULL,1,1,6.00,20.00,'A','01',NULL,3,'几乎全新','2026-05-23 16:45:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(5,'A-01-0005',3,3,NULL,2,2,5.00,18.00,'A','01',NULL,3,'','2026-05-24 11:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(6,'A-01-0006',4,4,NULL,1,1,7.00,22.00,'A','01',NULL,4,'','2026-05-25 08:30:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(7,'A-02-0001',5,2,NULL,1,2,15.00,59.00,'A','02',NULL,1,'Java经典','2026-05-18 13:20:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(8,'A-02-0002',5,2,NULL,3,0,10.00,35.00,'A','02',NULL,2,'有笔记','2026-05-19 10:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(9,'A-02-0003',6,5,NULL,1,1,20.00,79.00,'A','02',NULL,1,'','2026-05-20 15:30:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(10,'A-02-0004',7,4,NULL,2,1,18.00,69.00,'A','02',NULL,3,'极少划痕','2026-05-21 09:45:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(11,'A-02-0005',8,1,NULL,1,1,12.00,45.00,'A','02',NULL,4,'','2026-05-22 11:10:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(12,'A-02-0006',9,4,NULL,1,1,22.00,88.00,'A','02',NULL,3,'教材','2026-05-23 14:20:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(13,'A-02-0007',10,1,NULL,2,1,10.00,35.00,'A','02',NULL,1,'','2026-05-24 16:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(14,'A-02-0008',14,2,NULL,1,1,8.00,28.00,'A','02',NULL,2,'','2026-05-25 10:30:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(15,'B-01-0001',11,3,NULL,1,1,8.00,25.00,'B','01',NULL,1,'','2026-05-20 08:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(16,'B-01-0002',11,3,NULL,2,3,6.00,22.00,'B','01',NULL,2,'已退货-封面破损','2026-05-21 12:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(17,'B-01-0003',12,3,NULL,1,1,8.00,25.00,'B','01',NULL,1,'','2026-05-22 09:30:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(18,'B-01-0004',13,5,NULL,1,1,5.00,18.00,'B','01',NULL,4,'','2026-05-23 13:45:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(19,'B-01-0005',15,2,NULL,1,1,7.00,22.00,'B','01',NULL,1,'东野圭吾迷收藏','2026-05-24 15:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(20,'B-01-0006',16,1,NULL,1,1,12.00,38.00,'B','01',NULL,3,'','2026-05-25 10:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(21,'B-01-0007',17,1,NULL,1,1,12.00,38.00,'B','01',NULL,3,'','2026-05-26 09:00:00','2026-06-04 11:25:00','2026-06-04 11:25:00'),(83,'A-01-0007',19,NULL,NULL,1,1,45.00,0.00,'A','01','A-3-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(84,'A-01-0008',20,NULL,NULL,1,1,49.00,0.00,'A','01','A-3-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(85,'A-02-0009',21,NULL,NULL,1,1,35.00,0.00,'A','02','A-4-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:44:47'),(86,'A-02-0010',22,NULL,NULL,1,1,25.00,0.00,'A','02','A-4-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(87,'A-02-0011',23,NULL,NULL,2,1,39.00,0.00,'A','02','A-4-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(88,'B-01-0008',24,NULL,NULL,1,1,55.00,0.00,'B','01','B-1-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(89,'B-01-0009',25,NULL,NULL,1,1,25.00,0.00,'B','01','B-1-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(90,'B-01-0010',26,NULL,NULL,1,1,22.00,0.00,'B','01','B-1-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(91,'B-02-0001',27,NULL,NULL,1,1,59.00,0.00,'B','02','B-2-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(92,'B-02-0002',28,NULL,NULL,1,1,62.00,0.00,'B','02','B-2-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(93,'B-02-0003',29,NULL,NULL,1,1,49.00,0.00,'B','02','B-2-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(94,'C-01-0001',30,NULL,NULL,1,1,55.00,0.00,'C','01','C-1-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(95,'C-01-0002',31,NULL,NULL,1,1,69.00,0.00,'C','01','C-1-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(96,'C-01-0003',32,NULL,NULL,1,1,88.00,0.00,'C','01','C-1-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(97,'C-01-0004',33,NULL,NULL,1,1,45.00,0.00,'C','01','C-2-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(98,'C-02-0001',34,NULL,NULL,1,1,48.00,0.00,'C','02','C-2-2',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(99,'C-02-0002',35,NULL,NULL,1,1,45.00,0.00,'C','02','C-2-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(100,'D-01-0001',36,NULL,NULL,2,1,20.00,0.00,'D','01','D-1-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(101,'A-01-0009',8,NULL,NULL,2,1,35.00,0.00,'A','01','A-3-3',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(102,'B-01-0011',5,NULL,NULL,1,1,49.00,0.00,'B','01','B-3-1',1,NULL,'2026-06-04 12:22:07','2026-06-04 12:22:07','2026-06-04 12:22:07'),(103,'A-01-0010',3,4,NULL,2,2,8.00,8.00,'A','01','',1,'','2026-06-04 19:56:24','2026-06-04 19:56:24','2026-06-04 19:56:24'),(104,'A-02-0012',19,2,NULL,1,2,5.00,5.00,'A','02','',1,'','2026-06-04 19:56:44','2026-06-04 19:56:44','2026-06-04 19:56:44'),(105,'A-01-0011',38,NULL,7,1,2,39.00,39.00,'A','01','A-3-5',1,'测试入库-C++程序设计','2026-06-04 20:58:15','2026-06-04 20:58:15','2026-06-04 20:58:15');
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `major`
--

DROP TABLE IF EXISTS `major`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `major` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '专业名称',
  `college_id` bigint NOT NULL COMMENT '所属学院ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_college` (`college_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='专业表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `major`
--

LOCK TABLES `major` WRITE;
/*!40000 ALTER TABLE `major` DISABLE KEYS */;
INSERT INTO `major` VALUES (1,'计算机科学与技术',1,'2026-06-04 11:37:46'),(2,'软件工程',1,'2026-06-04 11:37:46'),(3,'人工智能',1,'2026-06-04 11:37:46'),(4,'通信工程',2,'2026-06-04 11:37:46'),(5,'电子信息工程',2,'2026-06-04 11:37:46'),(6,'数学与应用数学',3,'2026-06-04 11:37:46'),(7,'信息与计算科学',3,'2026-06-04 11:37:46'),(8,'工商管理',4,'2026-06-04 11:37:46'),(9,'经济学',4,'2026-06-04 11:37:46'),(10,'英语',5,'2026-06-04 11:37:46');
/*!40000 ALTER TABLE `major` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recycle_request`
--

DROP TABLE IF EXISTS `recycle_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recycle_request` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `seller_name` varchar(50) NOT NULL COMMENT '卖家姓名',
  `seller_phone` varchar(20) NOT NULL COMMENT '卖家电话',
  `book_title` varchar(200) NOT NULL COMMENT '书名',
  `isbn` varchar(20) DEFAULT NULL COMMENT 'ISBN号',
  `author` varchar(100) DEFAULT NULL COMMENT '作者',
  `publisher` varchar(100) DEFAULT NULL COMMENT '出版社',
  `category` varchar(50) DEFAULT NULL COMMENT '分类',
  `photo_url` varchar(500) DEFAULT NULL COMMENT '书籍照片URL',
  `usage_condition` varchar(500) DEFAULT NULL COMMENT '使用情况描述（破损/笔记/缺页等）',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-待审核 1-已通过(待确认) 2-已驳回 3-已确认(待付款) 4-已付款 5-已入库',
  `offer_price` decimal(10,2) DEFAULT NULL COMMENT '平台报价',
  `review_comment` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `reviewer_id` bigint DEFAULT NULL COMMENT '审核人ID',
  `payment_status` tinyint DEFAULT '0' COMMENT '付款状态: 0-未付款 1-已付款',
  `payment_time` datetime DEFAULT NULL COMMENT '付款时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '卖家确认时间',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_seller_phone` (`seller_phone`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='回收申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recycle_request`
--

LOCK TABLES `recycle_request` WRITE;
/*!40000 ALTER TABLE `recycle_request` DISABLE KEYS */;
INSERT INTO `recycle_request` VALUES (1,'赵同学','13811110001','高等数学第七版上册','9787562849063','同济大学数学系','高等教育出版社','教辅',NULL,'有少量笔记,封面完好',5,10.00,'品相良好,同意回收',1,1,NULL,NULL,'2026-05-15 14:00:00','2026-05-15 10:00:00','2026-06-04 11:37:46'),(2,'钱同学','13811110002','大学英语综合教程1','9787563523798','李荫华','上海外语教育出版社','教辅',NULL,'几乎全新,无笔记',6,12.00,'品相优秀,同意回收',1,1,NULL,NULL,'2026-05-16 11:00:00','2026-05-16 09:00:00','2026-06-04 11:37:46'),(3,'孙同学','13811110003','Java核心技术卷I','9787111632847','Cay S. Horstmann','机械工业出版社','计算机',NULL,'封面有轻微折痕',1,15.00,'同意回收',1,0,NULL,NULL,'2026-06-01 10:00:00','2026-06-01 08:00:00','2026-06-04 11:37:46'),(4,'李同学','13811110004','三体','9787544253994','刘慈欣','重庆出版社','科幻',NULL,'有少量笔记,封面完好',1,20.00,'',1,0,NULL,NULL,'2026-06-04 19:57:41','2026-06-03 15:00:00','2026-06-04 11:37:46'),(5,'周同学','13811110005','算法导论','9787115546081','Thomas H.Cormen','机械工业出版社','计算机',NULL,'笔记较多,6成新',2,NULL,'书籍破损严重,不适合回收',1,0,NULL,NULL,'2026-06-02 16:00:00','2026-06-02 12:00:00','2026-06-04 11:37:46'),(6,'测试用户','13800138000','测试教材',NULL,NULL,NULL,'教辅',NULL,NULL,1,10.00,'',1,0,NULL,NULL,'2026-06-04 19:57:34','2026-06-04 12:11:46','2026-06-04 12:11:46'),(7,'敖翔','17830879720','C++程序设计','','','','','','',5,0.00,'',1,1,'2026-06-04 20:06:09','2026-06-04 20:05:59','2026-06-04 20:05:33','2026-06-04 20:04:24','2026-06-04 20:04:24');
/*!40000 ALTER TABLE `recycle_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sales_order`
--

DROP TABLE IF EXISTS `sales_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sales_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `buyer_name` varchar(100) NOT NULL COMMENT '买家名称',
  `buyer_phone` varchar(20) NOT NULL COMMENT '联系电话',
  `buyer_address` varchar(255) DEFAULT NULL COMMENT '送货地址',
  `transaction_code` varchar(50) DEFAULT NULL COMMENT '交易码',
  `total_amount` decimal(10,2) DEFAULT '0.00' COMMENT '订单总金额',
  `status` tinyint DEFAULT '0' COMMENT '状态: 0-待付款, 1-已付款, 2-待发货, 3-已发货, 4-已完成, 5-已取消',
  `remark` text COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `pay_time` datetime DEFAULT NULL COMMENT '付款时间',
  `ship_time` datetime DEFAULT NULL COMMENT '发货时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_no` (`order_no`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_status` (`status`),
  KEY `idx_buyer_phone` (`buyer_phone`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sales_order`
--

LOCK TABLES `sales_order` WRITE;
/*!40000 ALTER TABLE `sales_order` DISABLE KEYS */;
INSERT INTO `sales_order` VALUES (1,'SO1717000001001','李明','13811112222','北京市朝阳区望京SOHO T1-1206','A1B2C3D4',56.00,4,NULL,'2026-05-20 10:00:00','2026-06-04 11:25:00','2026-05-20 10:01:00','2026-05-21 09:00:00','2026-05-23 15:00:00'),(2,'SO1717000002001','王芳','13822223333','上海市浦东新区张江高科技园区','E5F6G7H8',138.00,3,NULL,'2026-06-01 14:00:00','2026-06-04 11:25:00','2026-06-01 14:01:00','2026-06-02 10:00:00',NULL),(3,'SO1717000003001','陈静','13933334444','广州市天河区天河路385号','I9J0K1L2',97.00,1,NULL,'2026-06-02 20:00:00','2026-06-04 11:25:00','2026-06-02 20:01:00',NULL,NULL),(4,'SO1717000004001','刘洋','13744445555','深圳市南山区科技园','M3N4O5P6',38.00,5,NULL,'2026-06-03 09:00:00','2026-06-04 11:25:00',NULL,NULL,NULL),(5,'SO1717000005001','赵小雨','13666667777','武汉市洪山区珞喻路1037号','Q7R8S9T0',68.00,4,NULL,'2026-05-28 16:00:00','2026-06-04 11:25:00','2026-05-28 16:01:00','2026-05-29 08:00:00','2026-06-01 10:00:00'),(6,'SO1780546513744','敖翔','178888888888','D101','4576AAEE',25.00,4,NULL,'2026-06-04 12:15:13','2026-06-04 12:15:13','2026-06-04 12:15:14','2026-06-04 19:58:45','2026-06-04 20:07:37'),(7,'SO1780548182813','测试用户','13800138000','测试地址','0584921D',35.00,4,NULL,'2026-06-04 12:43:02','2026-06-04 12:43:02','2026-06-04 12:43:03','2026-06-04 19:58:40','2026-06-04 20:07:35'),(8,'SO1780574471292','敖翔','17800000000','16号楼','3D530D5E',13.00,4,NULL,'2026-06-04 20:01:11','2026-06-04 20:01:11','2026-06-04 20:01:11','2026-06-04 20:07:12','2026-06-04 20:07:32'),(9,'SO1780578623589','小明','17830879720','逸夫楼','4DACBAEC',59.00,4,'','2026-06-04 21:10:23','2026-06-04 21:10:23','2026-06-04 21:10:24','2026-06-04 21:10:46','2026-06-04 21:13:48'),(10,'SO1780578870749','小明','666','小明家','B570C3E1',39.00,4,NULL,'2026-06-04 21:14:30','2026-06-04 21:14:30','2026-06-04 21:14:31','2026-06-04 21:27:57','2026-06-04 21:28:36');
/*!40000 ALTER TABLE `sales_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sales_order_item`
--

DROP TABLE IF EXISTS `sales_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sales_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `inventory_id` bigint NOT NULL COMMENT '关联库存ID',
  `recycle_request_id` bigint DEFAULT NULL COMMENT '关联回收申请ID(用于追溯)',
  `book_title` varchar(200) NOT NULL COMMENT '书名快照',
  `quality` tinyint NOT NULL COMMENT '品质快照',
  `code` varchar(50) NOT NULL COMMENT '识别码快照',
  `sale_price` decimal(10,2) DEFAULT '0.00' COMMENT '销售价',
  `quantity` int DEFAULT '1' COMMENT '数量',
  `amount` decimal(10,2) DEFAULT '0.00' COMMENT '小计金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_inventory_id` (`inventory_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售订单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sales_order_item`
--

LOCK TABLES `sales_order_item` WRITE;
/*!40000 ALTER TABLE `sales_order_item` DISABLE KEYS */;
INSERT INTO `sales_order_item` VALUES (1,1,5,NULL,'活着',2,'A-01-0005',18.00,1,18.00,'2026-06-04 11:25:00'),(2,1,20,NULL,'三体',1,'B-01-0006',38.00,1,38.00,'2026-06-04 11:25:00'),(3,2,7,NULL,'Java核心技术 卷I',1,'A-02-0001',59.00,1,59.00,'2026-06-04 11:25:00'),(4,2,9,NULL,'算法导论',1,'A-02-0003',79.00,1,79.00,'2026-06-04 11:25:00'),(5,3,10,NULL,'深入理解计算机系统',2,'A-02-0004',69.00,1,69.00,'2026-06-04 11:25:00'),(6,3,13,NULL,'万历十五年',1,'A-02-0008',28.00,1,28.00,'2026-06-04 11:25:00'),(7,4,21,NULL,'三体III：死神永生',2,'B-01-0008',35.00,1,35.00,'2026-06-04 11:25:00'),(8,5,15,NULL,'高等数学（第七版）上册',1,'B-01-0001',25.00,1,25.00,'2026-06-04 11:25:00'),(9,5,17,NULL,'高等数学（第七版）下册',1,'B-01-0003',25.00,1,25.00,'2026-06-04 11:25:00'),(10,5,18,NULL,'大学英语综合教程1',1,'B-01-0004',18.00,1,18.00,'2026-06-04 11:25:00'),(11,6,1,NULL,'百年孤独',1,'A-01-0001',25.00,1,25.00,'2026-06-04 12:15:13'),(12,7,85,NULL,'设计模式：可复用面向对象软件的基础',1,'A-02-0009',35.00,1,35.00,'2026-06-04 12:43:02'),(13,8,104,NULL,'编译原理',1,'A-02-0012',5.00,1,5.00,'2026-06-04 20:01:11'),(14,8,103,NULL,'活着',2,'A-01-0010',8.00,1,8.00,'2026-06-04 20:01:11'),(15,9,7,NULL,'Java核心技术 卷I',1,'A-02-0001',59.00,1,59.00,'2026-06-04 21:10:23'),(16,10,105,NULL,'C++程序设计',1,'A-01-0011',39.00,1,39.00,'2026-06-04 21:14:30');
/*!40000 ALTER TABLE `sales_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role` varchar(20) DEFAULT 'staff' COMMENT '角色: admin-管理员, manager-经理, staff-员工',
  `status` tinyint DEFAULT '1' COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','管理员',NULL,'admin',1,'2026-04-25 23:35:17','2026-04-26 00:08:24'),(2,'zhangsan','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','张三','13800001001','manager',1,'2026-06-04 11:25:00','2026-06-04 11:31:14'),(3,'lisi','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','李四','13800001002','staff',1,'2026-06-04 11:25:00','2026-06-04 11:31:14'),(4,'wangwu','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','王五','13800001003','staff',1,'2026-06-04 11:25:00','2026-06-04 11:31:14'),(5,'zhaoliu','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','赵六','13800001004','staff',0,'2026-06-04 11:25:00','2026-06-04 11:31:14'),(6,'cangku','$2b$10$RkzWhFsK5fWFt2VHEQ8keOJs4xb9jrIm/cn3zVW46f7Ps0I3tsIvu','仓库管理员','13800001005','warehouse',1,'2026-06-04 11:42:39','2026-06-04 11:42:39');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `warehouse_shelf`
--

DROP TABLE IF EXISTS `warehouse_shelf`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `warehouse_shelf` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `warehouse_code` varchar(20) NOT NULL COMMENT '仓库编码',
  `warehouse_name` varchar(50) NOT NULL COMMENT '仓库名称',
  `shelf_code` varchar(20) NOT NULL COMMENT '货架编码',
  `shelf_name` varchar(50) NOT NULL COMMENT '货架名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_shelf` (`warehouse_code`,`shelf_code`),
  KEY `idx_warehouse` (`warehouse_code`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='仓库货架表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `warehouse_shelf`
--

LOCK TABLES `warehouse_shelf` WRITE;
/*!40000 ALTER TABLE `warehouse_shelf` DISABLE KEYS */;
INSERT INTO `warehouse_shelf` VALUES (1,'A','A仓库','01','01号货架',NULL,'2026-04-25 23:35:17'),(2,'A','A仓库','02','02号货架',NULL,'2026-04-25 23:35:17'),(3,'A','A仓库','03','03号货架',NULL,'2026-04-25 23:35:17'),(4,'B','B仓库','01','01号货架',NULL,'2026-04-25 23:35:17'),(5,'B','B仓库','02','02号货架',NULL,'2026-04-25 23:35:17');
/*!40000 ALTER TABLE `warehouse_shelf` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'secondhand_book'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-04 22:02:34
