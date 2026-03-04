package alternate.smartbus.utils;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;

public class QRCodeGenerator {

    // ==== توليد QR Code مبسط ====
    public static WritableImage generateSimpleQR(String data, int size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // ✅ خلفية بيضاء - تصحيح WHITE بدلاً من WHETE
        gc.setFill(Color.WHITE);  // ← هنا كان الخطأ
        gc.fillRect(0, 0, size, size);

        // إنشاء نمط QR مبسط
        Random random = new Random(data.hashCode());
        gc.setFill(Color.BLACK);

        int cellSize = size / 25; // 25x25 خلية

        // مربعات الزوايا الثلاثة
        drawQRCorner(gc, 0, 0, cellSize);
        drawQRCorner(gc, size - cellSize * 7, 0, cellSize);
        drawQRCorner(gc, 0, size - cellSize * 7, cellSize);

        // نمط التوقيت
        for (int i = 0; i < 5; i++) {
            int y = 6 * cellSize;
            int x = (8 + i) * cellSize;
            if (random.nextBoolean()) {
                gc.fillRect(x, y, cellSize, cellSize);
                gc.fillRect(y, x, cellSize, cellSize);
            }
        }

        // بيانات النص (تمثيل مبسط)
        for (int i = 0; i < Math.min(data.length(), 50); i++) {
            int row = 8 + (i / 10);
            int col = 8 + (i % 10);
            if (random.nextBoolean()) {
                gc.fillRect(col * cellSize, row * cellSize, cellSize, cellSize);
            }
        }

        return canvas.snapshot(null, null);
    }

    private static void drawQRCorner(GraphicsContext gc, int x, int y, int cellSize) {
        // المربع الخارجي
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, cellSize * 7, cellSize);
        gc.fillRect(x, y, cellSize, cellSize * 7);
        gc.fillRect(x, y + cellSize * 6, cellSize * 7, cellSize);
        gc.fillRect(x + cellSize * 6, y, cellSize, cellSize * 7);

        // المربع الداخلي الأبيض
        gc.setFill(Color.WHITE);
        gc.fillRect(x + cellSize, y + cellSize, cellSize * 5, cellSize * 5);

        // النقطة المركزية السوداء
        gc.setFill(Color.BLACK);
        gc.fillRect(x + cellSize * 2, y + cellSize * 2, cellSize * 3, cellSize * 3);
    }

    // ==== توليد تذكرة نصية ====
    public static String generateTicketText(Map<String, String> ticketData) {
        StringBuilder sb = new StringBuilder();

        sb.append("╔══════════════════════════════════════════╗\n");
        sb.append("║         SMARTBUS - TICKET              ║\n");
        sb.append("╠══════════════════════════════════════════╣\n");

        if (ticketData.containsKey("ticketNumber")) {
            sb.append(String.format("║ Ticket: %-36s ║\n",
                    ticketData.get("ticketNumber")));
        }

        if (ticketData.containsKey("passenger")) {
            sb.append(String.format("║ Passenger: %-32s ║\n",
                    ticketData.get("passenger")));
        }

        if (ticketData.containsKey("ligne")) {
            sb.append(String.format("║ Ligne: %-36s ║\n",
                    ticketData.get("ligne")));
        }

        if (ticketData.containsKey("date")) {
            sb.append(String.format("║ Date: %-36s ║\n",
                    ticketData.get("date")));
        }

        if (ticketData.containsKey("time")) {
            sb.append(String.format("║ Time: %-36s ║\n",
                    ticketData.get("time")));
        }

        if (ticketData.containsKey("price")) {
            sb.append(String.format("║ Price: %-35s ║\n",
                    ticketData.get("price") + " DT"));
        }

        if (ticketData.containsKey("seats")) {
            sb.append(String.format("║ Seats: %-35s ║\n",
                    ticketData.get("seats")));
        }

        sb.append("╠══════════════════════════════════════════╣\n");
        sb.append("║   Présentez ce billet au chauffeur     ║\n");
        sb.append("╚══════════════════════════════════════════╝\n");

        return sb.toString();
    }

    // ==== توليد بيانات للتذكرة ====
    public static Map<String, String> createTicketData(String ticketNumber,
                                                       String passengerName,
                                                       String ligne,
                                                       String date,
                                                       String time,
                                                       String price,
                                                       String seats) {

        Map<String, String> data = new HashMap<>();
        data.put("ticketNumber", ticketNumber);
        data.put("passenger", passengerName);
        data.put("ligne", ligne);
        data.put("date", date);
        data.put("time", time);
        data.put("price", price);
        data.put("seats", seats);

        return data;
    }

    // ==== توليد رمز فريد ====
    public static String generateUniqueCode() {
        return "SMART" + System.currentTimeMillis() % 1000000 +
                new Random().nextInt(1000);
    }
}