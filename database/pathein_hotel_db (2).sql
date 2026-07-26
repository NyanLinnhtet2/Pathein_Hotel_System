-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jul 26, 2026 at 03:35 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `pathein_hotel_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `amenities`
--

CREATE TABLE `amenities` (
  `amenity_id` int(11) NOT NULL,
  `hotel_id` int(11) DEFAULT NULL,
  `has_wifi` tinyint(1) DEFAULT 0,
  `has_parking` tinyint(1) DEFAULT 0,
  `has_pool` tinyint(1) DEFAULT 0,
  `has_gym` tinyint(1) DEFAULT 0,
  `has_breakfast` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `amenities`
--

INSERT INTO `amenities` (`amenity_id`, `hotel_id`, `has_wifi`, `has_parking`, `has_pool`, `has_gym`, `has_breakfast`) VALUES
(11, 2, 1, 1, 1, 1, 1),
(16, 1, 1, 1, 0, 0, 1);

-- --------------------------------------------------------

--
-- Table structure for table `hotels`
--

CREATE TABLE `hotels` (
  `hotel_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` enum('Hotel','Guest House') NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `check_in_time` time DEFAULT NULL,
  `check_out_time` time DEFAULT NULL,
  `min_price` decimal(10,2) DEFAULT NULL,
  `max_price` decimal(10,2) DEFAULT NULL,
  `google_maps_url` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `hotels`
--

INSERT INTO `hotels` (`hotel_id`, `name`, `type`, `phone`, `email`, `address`, `check_in_time`, `check_out_time`, `min_price`, `max_price`, `google_maps_url`) VALUES
(1, 'Naung Yoe', 'Hotel', '+954225179', 'naungyoe@gmail.com', 'Naung Yoe Hotel, Tadargyidan Road, Myoma Ward (Downtown), Myanmar (Burma)', '14:00:00', '11:00:00', 30000.00, 80000.00, 'https://maps.app.goo.gl/55tjeofB5AUM8cqM7'),
(2, 'Swen', 'Hotel', '09400700420', 'swen@gmail.com', 'No.72, Maha Bandoola Road, Croner of danitan Street, PatheinNo.72, Maha Bandoola Road, Croner of danitan Street, Pathein', '14:00:00', '11:00:00', 25000.00, 120000.00, 'https://maps.app.goo.gl/tFcqqZzK1ao4Wqti7');

-- --------------------------------------------------------

--
-- Table structure for table `hotel_images`
--

CREATE TABLE `hotel_images` (
  `image_id` int(11) NOT NULL,
  `hotel_id` int(11) DEFAULT NULL,
  `image_path` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `hotel_images`
--

INSERT INTO `hotel_images` (`image_id`, `hotel_id`, `image_path`) VALUES
(12, 2, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT61DE7y3Htdc9LLkXja8EKT5TC2-ypx_ZGBdKMB1J0PA&s=10'),
(13, 2, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQrP6Kbfq2gbAt7PKDQQaNX0WQ2yP89JlbwpVEkvmw8BA&s'),
(18, 1, 'images/29fcbc9e-a072-43ce-8f8e-1a6ab29f298c.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `ratings`
--

CREATE TABLE `ratings` (
  `rating_id` int(11) NOT NULL,
  `hotel_id` int(11) DEFAULT NULL,
  `user_id` int(11) NOT NULL,
  `star_rating` int(11) DEFAULT NULL CHECK (`star_rating` >= 1 and `star_rating` <= 5),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ratings`
--

INSERT INTO `ratings` (`rating_id`, `hotel_id`, `user_id`, `star_rating`, `created_at`) VALUES
(5, 2, 3, 5, '2026-07-24 18:27:49'),
(6, 2, 4, 1, '2026-07-24 19:43:05'),
(7, 1, 3, 5, '2026-07-24 20:10:02'),
(8, 2, 7, 5, '2026-07-25 15:06:12');

-- --------------------------------------------------------

--
-- Table structure for table `room_types`
--

CREATE TABLE `room_types` (
  `room_type_id` int(11) NOT NULL,
  `hotel_id` int(11) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `capacity` int(11) NOT NULL DEFAULT 1,
  `duration_type` enum('Overnight','Short-time') NOT NULL DEFAULT 'Overnight',
  `price_per_night` decimal(10,2) NOT NULL,
  `features` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `room_types`
--

INSERT INTO `room_types` (`room_type_id`, `hotel_id`, `name`, `capacity`, `duration_type`, `price_per_night`, `features`) VALUES
(21, 2, 'Single', 1, 'Overnight', 25000.00, 'Extra bed available for 10,000 MMK.'),
(22, 2, 'suite', 2, 'Overnight', 120000.00, 'Extra bed available for 15,000 MMK.'),
(31, 1, 'Single', 1, 'Overnight', 30000.00, 'Extra bed available for 10,000 MMK.'),
(32, 1, 'Duo', 2, 'Overnight', 50000.00, 'Extra bed available for 15,000 MMK.'),
(33, 1, 'Famiy', 4, 'Overnight', 80000.00, 'Extra bed available for 15,000 MMK.');

--
-- Triggers `room_types`
--
DELIMITER $$
CREATE TRIGGER `trg_room_types_after_delete` AFTER DELETE ON `room_types` FOR EACH ROW BEGIN
  UPDATE `hotels` SET
    `min_price` = (SELECT MIN(`price_per_night`) FROM `room_types` WHERE `hotel_id` = OLD.`hotel_id`),
    `max_price` = (SELECT MAX(`price_per_night`) FROM `room_types` WHERE `hotel_id` = OLD.`hotel_id`)
  WHERE `hotel_id` = OLD.`hotel_id`;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_room_types_after_insert` AFTER INSERT ON `room_types` FOR EACH ROW BEGIN
  UPDATE `hotels` SET
    `min_price` = (SELECT MIN(`price_per_night`) FROM `room_types` WHERE `hotel_id` = NEW.`hotel_id`),
    `max_price` = (SELECT MAX(`price_per_night`) FROM `room_types` WHERE `hotel_id` = NEW.`hotel_id`)
  WHERE `hotel_id` = NEW.`hotel_id`;
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `trg_room_types_after_update` AFTER UPDATE ON `room_types` FOR EACH ROW BEGIN
  UPDATE `hotels` SET
    `min_price` = (SELECT MIN(`price_per_night`) FROM `room_types` WHERE `hotel_id` = NEW.`hotel_id`),
    `max_price` = (SELECT MAX(`price_per_night`) FROM `room_types` WHERE `hotel_id` = NEW.`hotel_id`)
  WHERE `hotel_id` = NEW.`hotel_id`;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('admin','customer') NOT NULL DEFAULT 'customer',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `email`, `password`, `role`, `created_at`) VALUES
(3, 'Neon', 'neon@gmail.com', '$2a$10$QK9k1xLDFshVfIZuCdzRsu3eOVKA2Ha/8noD8FRcqP2NWVvGiAHaK', 'customer', '2026-07-23 20:40:37'),
(4, 'Ko Ko', 'koko@gmail.com', '$2a$10$Yql.eUU9UtbciAZDQDC1huyVejDPvauWs5zOF/QwwixYM9YyveRxS', 'customer', '2026-07-24 19:42:20'),
(5, 'admin', NULL, '$2a$10$nQPs4oJOnOt1vu9VtRJDUOoT9JSCZUtWQtHsdTATjcvnqatI872XG', 'admin', '2026-07-24 23:28:18'),
(6, 'James', 'james@gmail.com', '$2a$10$IUNkL4ma9AOMKy8hTnQE3.O5INtXiV6Lsm9O4k0awGE2Ble1YWLoy', 'customer', '2026-07-25 00:57:44'),
(7, 'Waiyan', 'waiyan123@gmail.com', '$2a$10$Ao/Y79Z6hL5K1PwuWPJWMOH7bBRaGM6CsfRFKF8qgJj8XEZMTKKvO', 'customer', '2026-07-25 15:05:16'),
(8, 'La Min Hein', 'laminhein2005@gmail.com', '$2a$10$Zm.238SGYqLph2E1IQDXdOWPvgQsVS72J3aSJcFg3Q5SFj3/IbB1a', 'customer', '2026-07-25 15:10:25');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `amenities`
--
ALTER TABLE `amenities`
  ADD PRIMARY KEY (`amenity_id`),
  ADD KEY `hotel_id` (`hotel_id`);

--
-- Indexes for table `hotels`
--
ALTER TABLE `hotels`
  ADD PRIMARY KEY (`hotel_id`),
  ADD KEY `idx_hotel_name` (`name`),
  ADD KEY `idx_hotel_type` (`type`);

--
-- Indexes for table `hotel_images`
--
ALTER TABLE `hotel_images`
  ADD PRIMARY KEY (`image_id`),
  ADD KEY `hotel_id` (`hotel_id`);

--
-- Indexes for table `ratings`
--
ALTER TABLE `ratings`
  ADD PRIMARY KEY (`rating_id`),
  ADD UNIQUE KEY `uniq_user_hotel` (`user_id`,`hotel_id`),
  ADD KEY `hotel_id` (`hotel_id`);

--
-- Indexes for table `room_types`
--
ALTER TABLE `room_types`
  ADD PRIMARY KEY (`room_type_id`),
  ADD KEY `hotel_id` (`hotel_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `amenities`
--
ALTER TABLE `amenities`
  MODIFY `amenity_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `hotels`
--
ALTER TABLE `hotels`
  MODIFY `hotel_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `hotel_images`
--
ALTER TABLE `hotel_images`
  MODIFY `image_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `ratings`
--
ALTER TABLE `ratings`
  MODIFY `rating_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `room_types`
--
ALTER TABLE `room_types`
  MODIFY `room_type_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=34;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `amenities`
--
ALTER TABLE `amenities`
  ADD CONSTRAINT `amenities_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `hotels` (`hotel_id`) ON DELETE CASCADE;

--
-- Constraints for table `hotel_images`
--
ALTER TABLE `hotel_images`
  ADD CONSTRAINT `hotel_images_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `hotels` (`hotel_id`) ON DELETE CASCADE;

--
-- Constraints for table `ratings`
--
ALTER TABLE `ratings`
  ADD CONSTRAINT `ratings_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `hotels` (`hotel_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `ratings_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `room_types`
--
ALTER TABLE `room_types`
  ADD CONSTRAINT `room_types_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `hotels` (`hotel_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
