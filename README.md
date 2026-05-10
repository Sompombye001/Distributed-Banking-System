Distributed Banking System
Project Overview

This project implements a Distributed Banking System in Java that allows multiple clients to connect to a server and perform banking operations such as creating accounts, depositing money, withdrawing funds, transferring money, and checking balances.

The system also supports distributed communication between multiple servers, allowing transfers between accounts located on different servers. The server uses multithreading to handle multiple clients simultaneously and locks to ensure thread-safe transactions.

If a remote transfer fails, the system performs a rollback to maintain consistency.

Features
Core Banking Operations
Create new accounts
Deposit money
Withdraw money
Transfer money between accounts
Check account balances
Distributed System Features
Remote transfer between servers
Server-to-server communication using sockets
Transaction rollback on failure
Concurrency
Multithreaded server
Thread-safe operations using locks
Safe concurrent access to accounts
System Architecture

The system contains the following components:

Client – Sends banking commands to the server
Server A – Handles client requests and manages accounts
Server B – Handles accounts on another server
Inter-server communication – Allows remote transfers between servers
Architecture Diagram
                +-------------+
                |   Client 1  |
                +-------------+
                       |
                       |
                       v
                +-------------+
                |             |
                |  Server A   |
                | (Bank Node) |
                |             |
                +-------------+
                       |
                       | Remote Transfer
                       |
                       v
                +-------------+
                |             |
                |  Server B   |
                | (Bank Node) |
                |             |
                +-------------+

                       ^
                       |
                +-------------+
                |   Client 2  |
                +-------------+
System Workflow
Local Operations
Client connects to server
Client sends a command
Server processes the request
Account is updated safely using locks
Server sends response to client
Remote Transfer Workflow
Client requests remote transfer
Server A withdraws money locally
Server A sends request to Server B
Server B deposits into remote account
If successful → transaction completes
If failure → rollback occurs on Server A




Project Structure
DistributedBankSystem/

Account.java
Bank.java
Client.java
ClientHandler.java
Server.java
RemoteTransferHandler.java
README.md
How to Compile

Open terminal in the project directory and run:
javac *.java

How to Run

Start Server A
java Server 5000

Start Server B
java Server 6000
 
Start Client
java Client localhost 5000

You can run multiple clients simultaneously to test concurrency.

Supported Commands

Create Account
CREATE <account_id>

Example

CREATE 1001
Deposit
DEPOSIT <account_id> <amount>

Example

DEPOSIT 1001 500
Withdraw
WITHDRAW <account_id> <amount>

Example

WITHDRAW 1001 200
Transfer (Same Server)
TRANSFER <from_account> <to_account> <amount>

Example

TRANSFER 1001 1002 100
Balance
BALANCE <account_id>

Example

BALANCE 1001
Remote Transfer
REMOTE_TRANSFER <from_account> <to_account> <amount>

Example

REMOTE_TRANSFER 1001 2001 300
Testing
Test 1 – Account Creation

Command

CREATE 1001

Expected Output

Account created successfully
Test 2 – Deposit

Command

DEPOSIT 1001 500

Expected Output

Deposit successful
Balance: 500
Test 3 – Withdraw

Command

WITHDRAW 1001 200

Expected Output

Withdraw successful
Balance: 300
Test 4 – Transfer

Command

TRANSFER 1001 1002 100

Expected Output

Transfer successful
Test 5 – Balance Check

Command

BALANCE 1001

Expected Output

Balance: 200
Test 6 – Remote Transfer

Command

REMOTE_TRANSFER 1001 2001 150

Expected Output

Remote transfer successful
Test 7 – Concurrent Clients

Multiple clients perform operations simultaneously.

Example:

Client 1

DEPOSIT 1001 100

Client 2

WITHDRAW 1001 50

Result:

No race conditions
Correct final balance
Test 8 – Remote Server Failure

Scenario:

Stop Server B
Try remote transfer

Expected Output

Remote transfer failed
Transaction rolled back

Balance remains unchanged.

Technologies Used

Java
TCP Sockets
Multithreading
Synchronization (ReentrantLock)
Distributed Communication
Conclusion

This project demonstrates a distributed banking system with:

Concurrent client handling
Thread-safe banking operations
Remote server communication
Transaction rollback on failure

The system ensures data consistency, reliability, and concurrency safety in a distributed environment.