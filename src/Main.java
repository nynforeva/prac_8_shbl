package designpatterns.module08;

import java.io.PrintWriter;
import java.io.IOException;
import java.util.*;

interface IReport {
    String generate();
}

class SalesReport implements IReport {
    private final List<String> data = Arrays.asList(
            "2007-10-20; Товар: Капучинатор; Сумма: 135000",
            "20007-10-21; Товар: Термос; Сумма: 2500",
            "2025-10-21; Товар: Капитошка; Сумма: 750000000"
    );

    @Override
    public String generate() {
        return String.join("\n", data);
    }
}

class UserReport implements IReport {
    private final List<String> data = Arrays.asList(
            "Ерболат; Активный клиент; Покупок: 76",
            "Эндрю буренко; Новый клиент; Покупок: 2",
            "Акконил; Неактивный клиент; Покупок: 0"
    );

    @Override
    public String generate() {
        return String.join("\n", data);
    }
}

abstract class ReportDecorator implements IReport {
    protected IReport report;
    public ReportDecorator(IReport report) {
        this.report = report;
    }
}

class DateFilterDecorator extends ReportDecorator {
    private String fromDate, toDate;
    public DateFilterDecorator(IReport report, String from, String to) {
        super(report);
        this.fromDate = from;
        this.toDate = to;
    }

    @Override
    public String generate() {
        String base = report.generate();
        StringBuilder filtered = new StringBuilder();
        for (String line : base.split("\n")) {
            if (line.matches(".*\\d{4}-\\d{2}-\\d{2}.*")) {
                String date = line.substring(0, 10);
                if (date.compareTo(fromDate) >= 0 && date.compareTo(toDate) <= 0) {
                    filtered.append(line).append("\n");
                }
            } else {
                filtered.append(line).append("\n");
            }
        }
        return filtered.toString().trim();
    }
}

class SortingDecorator extends ReportDecorator {
    private Comparator<String> comparator;
    public SortingDecorator(IReport report, Comparator<String> comp) {
        super(report);
        this.comparator = comp;
    }

    @Override
    public String generate() {
        List<String> lines = new ArrayList<>(Arrays.asList(report.generate().split("\n")));
        lines.sort(comparator);
        return String.join("\n", lines);
    }
}

class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String base = report.generate();
        String csv = base.replace("; ", ",");
        try (PrintWriter pw = new PrintWriter("report.csv")) {
            pw.println(csv);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return base + "\n(экспортировано в CSV)";
    }
}

class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String base = report.generate();
        try (PrintWriter pw = new PrintWriter("report.pdf")) {
            pw.println("PDF отчет:");
            pw.println(base);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return base + "\n(экспортировано в PDF)";
    }
}

interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getDeliveryStatus(String orderId);
}

class InternalDeliveryService implements IInternalDeliveryService {
    private final Map<String, String> statuses = new HashMap<>();

    @Override
    public void deliverOrder(String orderId) {
        statuses.put(orderId, "Доставка началась ");
        System.out.println("Внутренняя служба: доставка " + orderId + " отправлена");
    }

    @Override
    public String getDeliveryStatus(String orderId) {
        return statuses.getOrDefault(orderId, "Неизвестный заказ");
    }
}

class ExternalLogisticsServiceA {
    void shipItem(int itemId) {
        System.out.println("отправка товара с ID " + itemId);
    }

    String trackShipment(int shipmentId) {
        return "статус " + shipmentId + " едет";
    }
}

class ExternalLogisticsServiceB {
    void sendPackage(String packageInfo) {
        System.out.println("2: отправлен пакет " + packageInfo);
    }

    String checkPackageStatus(String trackingCode) {
        return "2: пакет " + trackingCode + " доставлен";
    }
}

class ExternalLogisticsServiceC {
    void initiate(String orderCode) {
        System.out.println("3: отправка по заказу " + orderCode);
    }

    String state(String code) {
        return "3: заказ " + code + " ожидает курьера";
    }
}

class LogisticsAdapterA implements IInternalDeliveryService {
    private final ExternalLogisticsServiceA serviceA = new ExternalLogisticsServiceA();
    @Override
    public void deliverOrder(String orderId) {
        serviceA.shipItem(orderId.hashCode());
    }
    @Override
    public String getDeliveryStatus(String orderId) {
        return serviceA.trackShipment(orderId.hashCode());
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {
    private final ExternalLogisticsServiceB serviceB = new ExternalLogisticsServiceB();
    @Override
    public void deliverOrder(String orderId) {
        serviceB.sendPackage(orderId);
    }
    @Override
    public String getDeliveryStatus(String orderId) {
        return serviceB.checkPackageStatus(orderId);
    }
}

class LogisticsAdapterC implements IInternalDeliveryService {
    private final ExternalLogisticsServiceC serviceC = new ExternalLogisticsServiceC();
    @Override
    public void deliverOrder(String orderId) {
        serviceC.initiate(orderId);
    }
    @Override
    public String getDeliveryStatus(String orderId) {
        return serviceC.state(orderId);
    }
}

class DeliveryServiceFactory {
    public static IInternalDeliveryService getService(String type) {
        return switch (type.toLowerCase()) {
            case "внутренняя" -> new InternalDeliveryService();
            case "a" -> new LogisticsAdapterA();
            case "b" -> new LogisticsAdapterB();
            case "c" -> new LogisticsAdapterC();
            default -> throw new IllegalArgumentException("Неизвестный тип службы: " + type);
        };
    }
}

public class Main {
    public static void main(String[] args) {
    }
}
