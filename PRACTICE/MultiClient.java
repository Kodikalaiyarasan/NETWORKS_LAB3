import java.net.*;
import java.io.*;

public class UDPClient {

    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress serverIP = InetAddress.getByName("localhost");

        BufferedReader userInput = new BufferedReader(
                new InputStreamReader(System.in));

        byte[] buffer = new byte[2048];

        while (true) {

            System.out.print("You: ");
            String msg = userInput.readLine();

            // Send message to server
            DatagramPacket packet = new DatagramPacket(
                    msg.getBytes(),
                    msg.getBytes().length,
                    serverIP,
                    8080);

            socket.send(packet);

            // Receive server reply
            DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
            socket.receive(reply);

            String response = new String(
                    reply.getData(),
                    0,
                    reply.getLength());

            System.out.println("Server: " + response);

            if (msg.equalsIgnoreCase("exit")) {
                break;
            }
        }

        socket.close();
    }
}
https://share.gemini.google/Pc46suGVyQUW
Because this hackathon is focused on Drunix (NPCI’s enterprise blockchain), you do not need to learn public Web3 concepts like crypto mining, gas fees, or Solidity/Ethereum.   Instead, Drunix is an enterprise, permissioned blockchain built on Hyperledger Fabric. Learning is much faster and cleaner because it uses standard programming languages (Go, Java, Node.js) and relational databases. 
    1. Fundamentals: Public vs. Permissioned BlockchainStart by understanding the difference between standard "crypto" and enterprise blockchain:Public Blockchains (Bitcoin/Ethereum): Anonymous, public, use gas fees, and slow consensus like Proof of Work/Stake.Permissioned Blockchains (Drunix / Hyperledger Fabric): Private, identity-driven (only authorized banks/nodes participate), zero gas fees, fast transaction speed, and fiat-based (Indian Rupees/e-Rupee).   2. Hyperledger Fabric Basics (The Foundation of Drunix)Drunix is built as an enhanced fork of Hyperledger Fabric v2.5. Learn these 4 core concepts:   Channels: Private sub-networks where only specific banks/organizations can see data (e.g., a channel between Bank A and Bank B for remittances).Chaincode (Smart Contracts): The business logic/code written in Go (Golang), Java, or Node.js that defines how records are written to the ledger.   Endorsement Policies: Rules defining which organizations must inspect and sign off on a transaction before it becomes official.World State: The database holding the current state of records (unlike public blockchains where you scan history, enterprise systems use a real DB to quickly read current balances or asset owners).3. Drunix Specifics (What Makes it Unique)NPCI optimized Hyperledger Fabric to handle India-scale payments. Focus on these key features:   Separation of Peers:Lite Peers (LP): Stateless nodes that simulate chaincode and return endorsements.   Committing Peers (CP): Nodes that validate and save finalized blocks to the ledger.   SQL Database Support: Standard Hyperledger Fabric uses NoSQL (LevelDB/CouchDB). Drunix supports YugabyteDB (Distributed SQL), allowing standard SQL queries on blockchain state.   KeyDB Transient Store: Uses in-memory caching to reduce network overhead for private data.   4. Hands-On Developer SetupTo build a working prototype for the hackathon, get comfortable with:Docker & Docker Compose: Drunix and its test networks run inside local Docker containers.   Chaincode Language: Pick Go (Golang) or Java/TypeScript to write smart contracts (e.g., a contract for transferring a tokenized invoice or asset).REST APIs / SDKs: How to write a simple backend (Node.js/Express or Python/FastAPI or Java/Spring Boot) that talks to the Drunix network using Fabric client SDKs or API endpoints.1.Step 1: Learn Basic Blockchain Concepts (Day 1):Understand how digital signatures, hashes, and ledgers work. Read about Permissioned Blockchains vs. Public Blockchains.2.Step 2: Understand Hyperledger Fabric Architecture (Days 2-3):Watch introductory videos on Hyperledger Fabric. Learn what Peers, Orderers, Channels, and Chaincode mean.3.Step 3: Clone the Drunix GitHub Repo & Run Test Network (Days 4-5):Install Docker and Go on your machine. Clone the official npci/drunix GitHub repository and run their local sample test network scripts.4.Step 4: Write & Deploy a Simple Chaincode (Days 6-7):Write a simple asset management chaincode (e.g., CreateAsset, TransferAsset) in Go or Node.js and deploy it to your local Drunix test channel.
