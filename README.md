# P2P File Sharing System

## Overview

This project is a Peer-to-Peer (P2P) File Sharing System built using Java sockets and a custom HTTP server. It allows users to upload files, discover files shared by other peers through a centralized tracker, and download files directly from other peers.

The tracker is responsible only for peer discovery. Actual file transfer occurs directly between peers.

---

## Architecture

```text
                    Tracker Server
                           |
                           |
        ------------------------------------
        |                                  |
        |                                  |
     Peer A                            Peer B
  (HTTP + Peer)                    (HTTP + Peer)
        |                                  |
        |                                  |
     Upload                          Download
        |                                  |
        -------- Direct File Transfer ------
```

---

## Components

### 1. HTTP Server

Handles:

* File uploads
* File listing
* Peer download requests

### 2. Tracker Server

Maintains a registry of:

```text
filename -> peer information
```

Example:

```text
demo1.txt -> 192.168.29.101:51483
demo2.txt -> 192.168.29.102:61234
```

Responsibilities:

* Register files
* Discover peers hosting a file

### 3. Peer Server

Runs on every peer.

Responsibilities:

* Listen for file requests from other peers
* Stream file bytes directly to requesting peers

### 4. Peer Client

Responsible for:

* Connecting to another peer
* Requesting a file
* Downloading and saving file contents

### 5. Tracker Client

Responsible for:

* Registering files with the tracker
* Querying the tracker to locate peers

---

## Features

### File Upload

Users can upload:

* Text files
* Images
* PDFs

Files are stored in:

```text
uploads/
```

### Automatic Registration

After upload:

```text
Upload
   ↓
Save File
   ↓
Register With Tracker
```

The tracker automatically updates its registry.

### Peer Discovery

Before downloading:

```text
Peer
   ↓
Tracker
   ↓
Peer Information
```

The tracker returns the peer hosting the requested file.

### Direct Peer-to-Peer Transfer

Files are transferred directly between peers without passing through the tracker.

### Startup Recovery

When a peer starts:

```text
Scan uploads/
      ↓
Register Existing Files
```

This ensures previously shared files are re-registered after application restarts.

---

## Request Flow

### Upload Flow

```text
User Upload
      ↓
HTTP Server
      ↓
Multipart Parser
      ↓
Save File
      ↓
Tracker Registration
```

### Download Flow

```text
User Requests File
        ↓
Tracker Lookup
        ↓
Receive Peer Information
        ↓
Connect To Peer
        ↓
Download File
```

---

## API Endpoints

### Upload File

```http
POST /upload
```

Uploads a file and automatically registers it with the tracker.

---

### List Local Files

```http
GET /api/files
```

Returns all files stored locally.

---

### Download Using Tracker

```http
POST /peer-download
```

Request Body:

```text
filename
```

Example:

```text
fruits.txt
```

The server:

1. Queries the tracker
2. Locates the peer
3. Downloads the file

---

### Register File (Tracker)

```http
POST /register-file
```

Request Body:

```text
filename|host|port
```

Example:

```text
fruits.txt|192.168.29.101|51483
```

---

### Locate Peer (Tracker)

```http
GET /peer?file=fruits.txt
```

Response:

```json
{
  "host": "192.168.29.101",
  "port": 51483
}
```

---

## Technologies Used

### Backend

* Java
* TCP Sockets
* ServerSocket
* Custom HTTP Parser
* Custom Multipart Parser

### Frontend

* React
* JavaScript

---

## Project Structure

```text
src/
 ├── peer/
 │    ├── PeerServer.java
 │    ├── PeerClient.java
 │    └── PeerHandler.java
 │
 ├── tracker/
 │    ├── TrackerServer.java
 │    ├── TrackerClient.java
 │    ├── TrackerRouting.java
 │    └── TrackerRegistryService.java
 │
 ├── services/
 │
 ├── models/
 │
 ├── utils/
 │
 └── Main.java
```

---

## Future Improvements

### Multiple Peers Per File

Support:

```text
demo1.txt
    ↓
Peer A
Peer B
Peer C
```

using:

```java
Map<String, List<PeerInfo>>
```

### Heartbeat Mechanism

Remove inactive peers automatically.

### Distributed Tracker

Move tracker into a dedicated standalone application.

### Network-wide File Listing

Allow users to view all files shared across the network.

### Chunk-Based Downloads

Support downloading different chunks of a file from multiple peers simultaneously.

---

## Learning Outcomes

This project demonstrates:

* Socket Programming
* TCP Communication
* HTTP Protocol Internals
* Multipart File Upload Handling
* Peer-to-Peer Networking
* Distributed System Design
* Client-Server Architecture
* File Streaming
* Service Discovery using a Tracker

---

Built as a learning project to understand how peer-to-peer systems such as BitTorrent perform peer discovery and file transfer.
