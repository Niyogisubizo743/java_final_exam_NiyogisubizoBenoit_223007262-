-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 19, 2025 at 03:59 PM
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
-- Database: `financemanagementsystem`
--

-- --------------------------------------------------------

--
-- Table structure for table `account`
--

CREATE TABLE `account` (
  `AccountID` int(11) NOT NULL,
  `AccountHolderID` int(11) NOT NULL,
  `AccountType` varchar(50) NOT NULL,
  `Balance` decimal(15,2) NOT NULL DEFAULT 0.00,
  `Status` enum('Active','Closed','Frozen') NOT NULL,
  `CreatedAt` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account`
--

INSERT INTO `account` (`AccountID`, `AccountHolderID`, `AccountType`, `Balance`, `Status`, `CreatedAt`) VALUES
(1, 1, 'Checking', 5500.25, 'Active', '2025-11-03 18:09:17'),
(2, 1, 'Savings', 125000.75, 'Active', '2025-11-03 18:09:17'),
(3, 2, 'Checking', 6654.50, 'Active', '2025-11-03 18:09:17'),
(4, 2, 'Savings', 50000.00, 'Frozen', '2025-11-03 18:09:17'),
(5, 2, 'saving', 20000.00, 'Active', '2025-11-05 14:54:04');

-- --------------------------------------------------------

--
-- Table structure for table `accountholder`
--

CREATE TABLE `accountholder` (
  `AccountHolderID` int(11) NOT NULL,
  `Username` varchar(50) NOT NULL,
  `PasswordHash` char(64) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `FullName` varchar(100) NOT NULL,
  `Role` enum('Customer','Employee','Manager') NOT NULL,
  `CreatedAt` datetime DEFAULT current_timestamp(),
  `LastLogin` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `accountholder`
--

INSERT INTO `accountholder` (`AccountHolderID`, `Username`, `PasswordHash`, `Email`, `FullName`, `Role`, `CreatedAt`, `LastLogin`) VALUES
(1, 'jdoe', 'default123', 'john.doe@example.com', 'John A. Doe', 'Employee', '2025-11-03 18:09:16', '2025-11-03 18:09:16'),
(2, 'asmith', '12345', 'anna@gmail.com', 'Anna', 'Customer', '2025-11-03 18:09:16', '2025-11-03 18:09:16'),
(3, 'benoit', 'admin123', 'benoit@gmail.com', 'BENOIT', 'Manager', '2025-11-03 18:09:16', '2025-11-03 18:09:16'),
(4, 'NIYOGISUBIZO', 'staff', 'niyogisubizo@gmail.com', 'NIYOGISUBZIO', 'Employee', '2025-11-03 18:09:16', '2025-11-03 18:09:16'),
(5, 'patrick', 'patrick', 'oreg@gmail.com', 'NIYORUREMA Patrick', 'Employee', '2025-11-05 14:39:58', NULL),
(6, 'david', 'david12', 'david@gmail.com', 'david', 'Manager', '2025-11-05 17:48:36', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `branch`
--

CREATE TABLE `branch` (
  `BranchID` int(11) NOT NULL,
  `Name` varchar(100) NOT NULL,
  `Address` varchar(255) DEFAULT NULL,
  `Capacity` int(11) DEFAULT NULL,
  `ManagerID` int(11) DEFAULT NULL,
  `Contact` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `branch`
--

INSERT INTO `branch` (`BranchID`, `Name`, `Address`, `Capacity`, `ManagerID`, `Contact`) VALUES
(1, 'KABEZA brach', 'kigalisst 234', 150, 3, '555-1000'),
(2, 'kabarondo branch', 'east 23', 80, 1, '555-2000'),
(3, 'musanze branch', 'north sst23', 120, 3, '555-3000'),
(4, 'remera branch', 'remera 123', 50, 4, '555-4000'),
(5, 'nyamirambo branch', 'nyc 443', 100, NULL, '5555-1212');

-- --------------------------------------------------------

--
-- Table structure for table `card`
--

CREATE TABLE `card` (
  `CardID` int(11) NOT NULL,
  `AccountID` int(11) NOT NULL,
  `CardType` varchar(50) NOT NULL,
  `CardNumber` varchar(20) NOT NULL,
  `ExpiryDate` date NOT NULL,
  `CreatedAt` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `card`
--

INSERT INTO `card` (`CardID`, `AccountID`, `CardType`, `CardNumber`, `ExpiryDate`, `CreatedAt`) VALUES
(1, 1, 'Debit', '4123456789010001', '2028-12-31', '2025-11-03 18:09:17'),
(2, 1, 'Credit', '5123456789010002', '2026-10-31', '2025-11-03 18:09:17'),
(3, 3, 'Debit', '4123456789010003', '2027-05-31', '2025-11-03 18:09:17'),
(4, 3, 'Credit', '5123456789010004', '2025-11-30', '2025-11-03 18:09:17');

-- --------------------------------------------------------

--
-- Table structure for table `loan`
--

CREATE TABLE `loan` (
  `LoanID` int(11) NOT NULL,
  `AccountHolderID` int(11) NOT NULL,
  `LoanType` varchar(50) NOT NULL,
  `Amount` decimal(15,2) NOT NULL,
  `InterestRate` decimal(5,4) NOT NULL,
  `CreatedAt` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan`
--

INSERT INTO `loan` (`LoanID`, `AccountHolderID`, `LoanType`, `Amount`, `InterestRate`, `CreatedAt`) VALUES
(1, 1, 'Mortgage', 350000.00, 0.0450, '2025-11-03 18:09:17'),
(2, 2, 'Personal', 15000.00, 0.0725, '2025-11-03 18:09:17'),
(3, 1, 'Auto', 45000.00, 0.0510, '2025-11-03 18:09:17'),
(4, 2, 'Student', 80000.00, 0.0600, '2025-11-03 18:09:17'),
(5, 2, 'Bank loan', 237737.00, 0.0900, '2025-11-05 14:52:47');

-- --------------------------------------------------------

--
-- Table structure for table `loanbranch`
--

CREATE TABLE `loanbranch` (
  `LoanID` int(11) NOT NULL,
  `BranchID` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loanbranch`
--

INSERT INTO `loanbranch` (`LoanID`, `BranchID`) VALUES
(1, 1),
(1, 3),
(2, 2),
(3, 1);

-- --------------------------------------------------------

--
-- Table structure for table `transaction`
--

CREATE TABLE `transaction` (
  `TransactionID` int(11) NOT NULL,
  `AccountID` int(11) NOT NULL,
  `OrderNumber` varchar(50) DEFAULT NULL,
  `Date` datetime DEFAULT current_timestamp(),
  `Status` enum('Pending','Completed','Failed') NOT NULL,
  `TotalAmount` decimal(10,2) NOT NULL,
  `PaymentMethod` varchar(50) DEFAULT NULL,
  `Notes` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaction`
--

INSERT INTO `transaction` (`TransactionID`, `AccountID`, `OrderNumber`, `Date`, `Status`, `TotalAmount`, `PaymentMethod`, `Notes`) VALUES
(1, 1, 'TRX001', '2025-11-03 18:09:17', 'Completed', 150.00, 'Debit Card', 'Online purchase'),
(2, 3, 'TRX002', '2025-11-03 18:09:17', 'Completed', 3500.00, 'Wire Transfer', 'Rent payment'),
(3, 1, 'TRX003', '2025-11-03 18:09:17', 'Failed', 25.00, 'ACH', 'ATM withdrawal attempt'),
(4, 2, 'TRX004', '2025-11-03 18:09:17', 'Completed', 1000.00, 'Deposit', 'Monthly salary deposit'),
(5, 3, 'DEP1762350009734', '2025-11-05 15:40:09', 'Completed', 5000.00, 'Deposit', 'deposits'),
(6, 3, 'DEP1762360609259', '2025-11-05 18:36:49', 'Completed', 454.00, 'Deposit', 'ydtdyttdt');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `account`
--
ALTER TABLE `account`
  ADD PRIMARY KEY (`AccountID`),
  ADD KEY `AccountHolderID` (`AccountHolderID`);

--
-- Indexes for table `accountholder`
--
ALTER TABLE `accountholder`
  ADD PRIMARY KEY (`AccountHolderID`),
  ADD UNIQUE KEY `Username` (`Username`),
  ADD UNIQUE KEY `Email` (`Email`);

--
-- Indexes for table `branch`
--
ALTER TABLE `branch`
  ADD PRIMARY KEY (`BranchID`),
  ADD UNIQUE KEY `Name` (`Name`),
  ADD KEY `ManagerID` (`ManagerID`);

--
-- Indexes for table `card`
--
ALTER TABLE `card`
  ADD PRIMARY KEY (`CardID`),
  ADD UNIQUE KEY `CardNumber` (`CardNumber`),
  ADD KEY `AccountID` (`AccountID`);

--
-- Indexes for table `loan`
--
ALTER TABLE `loan`
  ADD PRIMARY KEY (`LoanID`),
  ADD KEY `AccountHolderID` (`AccountHolderID`);

--
-- Indexes for table `loanbranch`
--
ALTER TABLE `loanbranch`
  ADD PRIMARY KEY (`LoanID`,`BranchID`),
  ADD KEY `BranchID` (`BranchID`);

--
-- Indexes for table `transaction`
--
ALTER TABLE `transaction`
  ADD PRIMARY KEY (`TransactionID`),
  ADD UNIQUE KEY `OrderNumber` (`OrderNumber`),
  ADD KEY `AccountID` (`AccountID`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `account`
--
ALTER TABLE `account`
  MODIFY `AccountID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `accountholder`
--
ALTER TABLE `accountholder`
  MODIFY `AccountHolderID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `branch`
--
ALTER TABLE `branch`
  MODIFY `BranchID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `card`
--
ALTER TABLE `card`
  MODIFY `CardID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `loan`
--
ALTER TABLE `loan`
  MODIFY `LoanID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `transaction`
--
ALTER TABLE `transaction`
  MODIFY `TransactionID` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `account`
--
ALTER TABLE `account`
  ADD CONSTRAINT `account_ibfk_1` FOREIGN KEY (`AccountHolderID`) REFERENCES `accountholder` (`AccountHolderID`);

--
-- Constraints for table `branch`
--
ALTER TABLE `branch`
  ADD CONSTRAINT `branch_ibfk_1` FOREIGN KEY (`ManagerID`) REFERENCES `accountholder` (`AccountHolderID`);

--
-- Constraints for table `card`
--
ALTER TABLE `card`
  ADD CONSTRAINT `card_ibfk_1` FOREIGN KEY (`AccountID`) REFERENCES `account` (`AccountID`);

--
-- Constraints for table `loan`
--
ALTER TABLE `loan`
  ADD CONSTRAINT `loan_ibfk_1` FOREIGN KEY (`AccountHolderID`) REFERENCES `accountholder` (`AccountHolderID`);

--
-- Constraints for table `loanbranch`
--
ALTER TABLE `loanbranch`
  ADD CONSTRAINT `loanbranch_ibfk_1` FOREIGN KEY (`LoanID`) REFERENCES `loan` (`LoanID`),
  ADD CONSTRAINT `loanbranch_ibfk_2` FOREIGN KEY (`BranchID`) REFERENCES `branch` (`BranchID`);

--
-- Constraints for table `transaction`
--
ALTER TABLE `transaction`
  ADD CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`AccountID`) REFERENCES `account` (`AccountID`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
