package udptimedate;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Arrays;

public class ClientNIST {
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Usage: java ClientNIST <hostname> <port>");
            return;
        }

        String serverName = args[0];
        int port = Integer.parseInt(args[1]);

        /*
         * DONE:
         *  - Send an empty UDP packet to the specified hostname and port
         *  - Receive a 4-byte reply packet from the server
         *  - Extract the 4 bytes from the reply and store them in a byte array
         *  - Call the provided method with this array to decode and print the result
         */

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverIP = InetAddress.getByName(serverName);
            String request = "arbitrary";

            DatagramPacket requestPacket = new DatagramPacket(
                    request.getBytes(),
                    request.getBytes().length,
                    serverIP,
                    port
            );
            socket.send(requestPacket);

            DatagramPacket replyPacket = new DatagramPacket(new byte[1024], 1024);
            socket.receive(replyPacket); /* Blocking call, program will now wait */

            byte[] reply = Arrays.copyOf(replyPacket.getData(), replyPacket.getLength());
            printTimeFromBytes(reply);

            // Socket closes automatically here,
            // thanks to try-with-resources block
            // socket.close()
        }
        catch (IOException e) {
            // UnknownHostException and IOException
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts a 4-byte response (representing seconds since 1900-01-01 UTC)
     * into a formatted time string in the Eastern Time Zone and prints it.
     * <p>
     * Do not modify this method.
     */
    public static void printTimeFromBytes(byte[] bytes) {
        if (bytes.length != 4) {
            System.out.println("Error: expected 4 bytes, but received " + bytes.length);
            return;
        }
        // Convert the 4 bytes into a signed int, then interpret as unsigned
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        int signedValue = buffer.getInt();
        long unsignedValue = signedValue & 0xFFFFFFFFL;

        System.out.println("Raw time value: " + unsignedValue);

        // Set the NIST epoch: 1900-01-01 00:00:00 UTC
        ZonedDateTime epoch =
                ZonedDateTime.of(1900, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));

        //Add the number of seconds to the NIST epoch,
        // and convert the result to the Eastern Time zone.
        ZonedDateTime easternTime =
                epoch.plusSeconds(unsignedValue).
                        withZoneSameInstant(ZoneId.of("America/New_York"));

        System.out.println("Formatted time: " + easternTime);
    }
}
