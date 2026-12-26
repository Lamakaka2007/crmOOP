package az.avtoservis.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.util.Set;

/**
 * Müştəri linkinin ünvanı. Noutbukda "localhost" açılsa da, QR-də Wi-Fi ünvanı olmalıdır,
 * çünki telefon üçün "localhost" telefonun özüdür.
 */
@Component
public class PublicUrl {
    private static final Set<String> LOCAL = Set.of("localhost", "127.0.0.1", "[::1]", "0:0:0:0:0:0:0:1");

    private final String configured;

    public PublicUrl(@Value("${app.public-url:}") String configured) {
        this.configured = configured.strip().replaceAll("/+$", "");
    }

    public String tracking(HttpServletRequest request, String token) {
        return base(request) + "/t/" + token;
    }

    private String base(HttpServletRequest request) {
        if (!configured.isEmpty()) {
            return configured;
        }
        String host = request.getServerName();
        if (LOCAL.contains(host)) {
            host = wifiAddress(host);
        }
        int port = request.getServerPort();
        boolean standard = port == 80 || port == 443;
        return request.getScheme() + "://" + host + (standard ? "" : ":" + port);
    }

    private static String wifiAddress(String fallback) {
        try (DatagramSocket socket = new DatagramSocket()) {
            // Paket göndərilmir: sistem yalnız hansı şəbəkə kartını seçəcəyini deyir
            socket.connect(new InetSocketAddress(InetAddress.getByName("192.0.2.1"), 9));
            InetAddress address = socket.getLocalAddress();
            if (address.isSiteLocalAddress()) {
                return address.getHostAddress();
            }
        } catch (IOException | RuntimeException e) {
            // internet yoxdursa, aşağıda kartları özümüz yoxlayırıq
        }
        try {
            return NetworkInterface.networkInterfaces()
                    .flatMap(NetworkInterface::inetAddresses)
                    .filter(InetAddress::isSiteLocalAddress)
                    .map(InetAddress::getHostAddress)
                    .findFirst().orElse(fallback);
        } catch (IOException e) {
            return fallback;
        }
    }
}
