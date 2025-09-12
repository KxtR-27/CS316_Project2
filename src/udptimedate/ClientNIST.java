package udptimedate;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class ClientNIST {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println("Usage: java ClientNIST <hostname> <port>");
            return;
        }

        String serverName = args[0];
        int port = Integer.parseInt(args[1]);

        /*
         * TODO:
         *  - Send an empty UDP packet to the specified hostname and port
         *  - Receive a 4-byte reply packet from the server
         *  - Extract the 4 bytes from the reply and store them in a byte array
         *  - Call the provided method with this array to decode and print the result
         */

    }

    /**
     * Converts a 4-byte response (representing seconds since 1900-01-01 UTC)
     * into a formatted time string in the Eastern Time Zone and prints it.
     *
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
