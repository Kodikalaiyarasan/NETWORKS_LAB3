Import java.io.*;
import java.net.*;
import java.util.*;

public class TCPSender {

    static final int WINDOW_SIZE = 4;
    static final int TIMEOUT = 3000;

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
        );

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter message: ");
        String message = sc.nextLine();

        System.out.print("Enter packet size: ");
        int packetSize = sc.nextInt();

        if (packetSize <= 0) {
            System.out.println("Packet size must be positive.");
            socket.close();
            return;
        }

        // Divide the message into packets
        ArrayList<String> packets = new ArrayList<>();

        int sequenceNumber = 0;

        for (int i = 0; i < message.length(); i += packetSize) {

            int end = Math.min(i + packetSize, message.length());

            String data = message.substring(i, end);

            packets.add(sequenceNumber + ":" + data);

            sequenceNumber++;
        }

        int totalPackets = packets.size();

        System.out.println("\nTotal packets = " + totalPackets);
        System.out.println("Window Size = " + WINDOW_SIZE);

        for (String p : packets) {
            System.out.println(p);
        }

        // Go-Back-N variables
        int base = 0;
        int nextSeq = 0;

        long timerStart = 0;

        Random random = new Random();

        final double LOSS_PROBABILITY = 0.20;

        // Main Go-Back-N loop
        while (base < totalPackets) {

            // Send packets while the window has space
            while (nextSeq < totalPackets &&
                   nextSeq < base + WINDOW_SIZE) {

                String data = packets.get(nextSeq);

                if (random.nextDouble() < LOSS_PROBABILITY) {

                    System.out.println(
                            "SIMULATED LOSS -> Packet " + nextSeq
                    );

                } else {

                    out.println(data);

                    System.out.println(
                            "Sent Packet -> " + nextSeq
                    );
                }

                // Start timer for the oldest outstanding packet
                if (base == nextSeq) {
                    timerStart = System.currentTimeMillis();
                }

                nextSeq++;
            }

            try {

                // Wait for ACK, checking the timer periodically
                socket.setSoTimeout(500);

                String ackMessage = in.readLine();

                if (ackMessage == null) {
                    throw new EOFException("Receiver disconnected.");
                }

                // ACK format: ACK:x
                int ackNumber = Integer.parseInt(
                        ackMessage.substring(4)
                );

                System.out.println(
                        "Received ACK -> " + ackNumber
                );

                // Slide the window using cumulative ACK
                if (ackNumber >= base && ackNumber < nextSeq) {

                    base = ackNumber + 1;

                    System.out.println(
                            "Window slides. New base = " + base
                    );

                    // Restart timer for the new oldest packet
                    if (base < nextSeq) {
                        timerStart = System.currentTimeMillis();
                    }
                }

            } catch (SocketTimeoutException e) {

                // Check whether the retransmission timer expired
                if (base < nextSeq) {

                    long elapsed =
                            System.currentTimeMillis() - timerStart;

                    if (elapsed >= TIMEOUT) {

                        System.out.println("\n*** TIMEOUT ***");

                        System.out.println(
                                "Retransmitting from Packet " + base
                        );

                        // Go-Back-N: retransmit all outstanding packets
                        for (int i = base; i < nextSeq; i++) {

                            out.println(packets.get(i));

                            System.out.println(
                                    "Retransmitted Packet -> " + i
                            );
                        }

                        timerStart = System.currentTimeMillis();

                        System.out.println();
                    }
                }
            }
        }

        System.out.println(
                "\nAll packets successfully transmitted!"
        );

        out.println("END");

        socket.close();
    }
}



Explai thsi code line by line in detail
