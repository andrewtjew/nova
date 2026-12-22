CREATE DATABASE IF NOT EXISTS `mr`; 

CREATE TABLE `mr`.`endpoint` (
  `identifier` varchar(256) NOT NULL,
  `namespaceId` bigint NOT NULL,
  `lastUpdated` datetime NOT NULL,
  `endPoint` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`identifier`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE `mr`.`namespace` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `namespace` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `namespace_UNIQUE` (`namespace`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE `mr`.`server` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `namespaceId` bigint NOT NULL,
  
  `hostName` varchar(160) NOT NULL,
  `macAddress` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `status` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `serverId` bigint NOT NULL,
  `created` datetime NOT NULL,
  `operatingSystem` varchar(45) DEFAULT NULL,
  `computerModel` varchar(45) DEFAULT NULL,
  `processor` varchar(100) DEFAULT NULL,
  `processorMaximumFrequency` bigint DEFAULT NULL,
  `load` double DEFAULT NULL,
  `logicalProcessors` int DEFAULT NULL,
  `physicalProcessors` int DEFAULT NULL,
  `physicalMemoryCapacity` bigint DEFAULT NULL,
  `physicalMemoryAvailable` bigint DEFAULT NULL,
  `runtimeMemoryCapacity` bigint DEFAULT NULL,
  `runtimeMemoryAvailable` bigint DEFAULT NULL,
  `storageCapacity` bigint DEFAULT NULL,
  `storageAvailable` bigint DEFAULT NULL,
  `meters` varchar(1000) DEFAULT NULL,
  `rate` double DEFAULT NULL,
  `averageLatency` double DEFAULT NULL,
  `maximumLatency` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `time` (`created`,`serverId`)
) ENGINE=InnoDB AUTO_INCREMENT=8648 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
