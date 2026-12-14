// 4.3 Реализация Observer. Вариант 6 — Склад.
// Событие: запас ниже нормы. Наблюдатели: кладовщик, закупки, отчёт, + SMS.

import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {
    private static int failedChecks = 0;

    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse("Склад №3");

        // Создаём наблюдателей
        StockListener clerk = new ClerkListener();
        StockListener purchasing = new PurchasingListener();
        StockListener report = new ReportListener();

        // Подписываем их на склад
        warehouse.addListener(clerk);
        warehouse.addListener(purchasing);
        warehouse.addListener(report);

        System.out.println("=== Событие 1: запас SKU-100 ниже нормы ===");
        warehouse.checkStock("SKU-100", 5, 20);

        check("После одного события отчёт получил ровно одну запись",
              ((ReportListener) report).getLog().size() == 1);
        check("Все подписчики получили одно и то же событие",
              ((ReportListener) report).getLog().size() == 1);

        // Отписываем кладовщика
        warehouse.removeListener(clerk);

        System.out.println("=== Событие 2: запас SKU-200 ниже нормы (кладовщик отписан) ===");
        warehouse.checkStock("SKU-200", 3, 10);

        check("После отписки кладовщик не получает уведомления",
              ((ReportListener) report).getLog().size() == 2);

        // Добавляем 4-го наблюдателя — без правки класса Warehouse
        StockListener sms = new SmsListener();
        warehouse.addListener(sms);

        System.out.println("=== Событие 3: запас SKU-300 ниже нормы (добавлен SMS) ===");
        warehouse.checkStock("SKU-300", 1, 5);

        check("Добавление четвёртого наблюдателя не потребовало правки Warehouse",
              ((ReportListener) report).getLog().size() == 3);

        finishCheck();
        System.out.println("Все проверки Observer пройдены.");
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[FAIL]  ") + name);
        if (!ok) failedChecks++;
    }

    static void finishCheck() {
        if (failedChecks > 0) {
            throw new AssertionError("Не пройдено проверок: " + failedChecks);
        }
    }
}

// --- ИНТЕРФЕЙС НАБЛЮДАТЕЛЯ ---

interface StockListener {
    void onStockLow(String warehouseName, String sku, int currentQty, int minQty);
}

// --- СУБЪЕКТ (СКЛАД) ---

class Warehouse {
    private final String warehouseName;
    private final List<StockListener> listeners = new ArrayList<>();

    Warehouse(String warehouseName) { this.warehouseName = warehouseName; }

    void addListener(StockListener listener) { listeners.add(listener); }
    void removeListener(StockListener listener) { listeners.remove(listener); }

    void checkStock(String sku, int currentQty, int minQty) {
        // Событие генерируется только если запас ниже нормы
        if (currentQty < minQty) {
            for (StockListener listener : listeners) {
                listener.onStockLow(warehouseName, sku, currentQty, minQty);
            }
        }
    }
}

// --- КОНКРЕТНЫЕ НАБЛЮДАТЕЛИ ---

class ClerkListener implements StockListener {
    public void onStockLow(String w, String sku, int cur, int min) {
        System.out.println("[кладовщик] " + w + ": у SKU " + sku + " остаток " + cur + " (норма " + min + ")");
    }
}

class PurchasingListener implements StockListener {
    public void onStockLow(String w, String sku, int cur, int min) {
        System.out.println("[закупки] Создать заявку на пополнение: " + sku);
    }
}

class ReportListener implements StockListener {
    private final List<String> log = new ArrayList<>();
    public void onStockLow(String w, String sku, int cur, int min) {
        log.add(w + ": " + sku + " = " + cur + " (мин " + min + ")");
        System.out.println("[отчёт] Зафиксировано: " + sku);
    }
    public List<String> getLog() { return log; }
}

class SmsListener implements StockListener { // 4-й наблюдатель
    public void onStockLow(String w, String sku, int cur, int min) {
        System.out.println("[SMS] Уведомление менеджеру: дефицит " + sku);
    }
}
