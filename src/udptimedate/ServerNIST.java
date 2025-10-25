package udptimedate;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class ServerNIST {
    public static void main(String[] args) {
        /*
         * DONE:
         *  - Create a DatagramSocket to listen on the specified port
         *  - Wait for a request from the client (ignore the packet content)
         *  - Call the provided method to generate the 4-byte array
         *  - Send the reply with the 4-byte array as payload back to the client
         */

        int serverPort = 37;

        // try-with-resources block autocloses the socket at the end
        // try (declare and initialize autocloseable object) { ... }
        try (DatagramSocket serverSocket = new DatagramSocket(serverPort)) {
            DatagramPacket clientRequest = new DatagramPacket(new byte[1024], 1024);

            // For this project, the server process is interrupted manually.
            //noinspection InfiniteLoopStatement
            while (true) {
                serverSocket.receive(clientRequest);
                InetAddress clientIP = clientRequest.getAddress();
                int clientPort = clientRequest.getPort();

                byte[] reply = getCurrentTimeBytes();
                DatagramPacket replyPacket = new DatagramPacket(
                        reply,
                        reply.length,
                        clientIP,
                        clientPort
                );
                serverSocket.send(replyPacket);
            }
        }
        catch (IOException e) {
            // SocketException and IOException
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the current time as a 4-byte array representing the number of seconds
     * since 1900-01-01 00:00:00 UTC, following the NIST time protocol.
     * <p>
     * Do not modify this method.
     */
    public static byte[] getCurrentTimeBytes() {
        // Current time in UTC
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));

        // NIST epoch: 1900-01-01 00:00:00 UTC
        ZonedDateTime epoch = ZonedDateTime.of(1900, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));

        // Compute the number of seconds between epoch and now
        long secondsSince1900 = now.toEpochSecond() - epoch.toEpochSecond();

        // Convert the number of seconds to a 4-byte array
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putInt((int) secondsSince1900);
        return buffer.array();
    }
}

