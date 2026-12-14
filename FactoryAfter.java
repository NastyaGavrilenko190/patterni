// 3.3 Реализация Factory Method. Вариант 6 — Склад.
// Фабрика создаёт тип тары: поддон, бочку, еврокуб; четвёртый тип — ящик.

import java.util.ArrayList;
import java.util.List;

public class FactoryAfter {
    private static int failedChecks = 0;

    public static void main(String[] args) {
        // Создаём фабрики (создателей) — по одной на каждый тип тары
        ContainerCreator palletCreator = new PalletCreator();
        ContainerCreator barrelCreator = new BarrelCreator();
        ContainerCreator ibcCreator = new IBCCreator();
        ContainerCreator crateCreator = new CrateCreator(); // 4-й тип — ящик

        // Создаём тару через фабрики — без единого if по типу тары
        Container p1 = palletCreator.createContainer(1200);
        Container p2 = barrelCreator.createContainer(200);
        Container p3 = ibcCreator.createContainer(1000);
        Container p4 = crateCreator.createContainer(60);

        // Проверки
        check("Описание поддона не пустое и содержит объём",
              p1.description().contains("1200"));
        check("Описание бочки не пустое и содержит объём",
              p2.description().contains("200"));
        check("Описание еврокуба не пустое и содержит объём",
              p3.description().contains("1000"));
        check("Тип созданного объекта соответствует ожидаемому создателю",
              p1.getClass().getSimpleName().equals("Pallet"));
        check("Четвёртый тип (ящик) работает наравне с остальными",
              p4.description().contains("60"));
        check("Тип четвёртого объекта корректен",
              p4.getClass().getSimpleName().equals("Crate"));

        // Ветвление вынесено из main — в main нет ни if, ни switch
        finishCheck();
        System.out.println("Все проверки Factory Method пройдены.");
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

// --- ПРОДУКТЫ (тара) ---

interface Container {
    String description();
    double capacityLiters();
}

class Pallet implements Container {
    private double cap;
    Pallet(double c) { cap = c; }
    public String description() { return "Поддон: объём " + cap + " л, для коробок и мешков"; }
    public double capacityLiters() { return cap; }
}

class Barrel implements Container {
    private double cap;
    Barrel(double c) { cap = c; }
    public String description() { return "Бочка: объём " + cap + " л, для жидкостей"; }
    public double capacityLiters() { return cap; }
}

class IBC implements Container {
    private double cap;
    IBC(double c) { cap = c; }
    public String description() { return "Еврокуб: объём " + cap + " л, для наливных грузов"; }
    public double capacityLiters() { return cap; }
}

class Crate implements Container { // 4-й тип — добавлен новым классом, старые не тронуты
    private double cap;
    Crate(double c) { cap = c; }
    public String description() { return "Ящик: объём " + cap + " л, для штучных товаров"; }
    public double capacityLiters() { return cap; }
}

// --- СОЗДАТЕЛИ (ФАБРИКИ) ---

interface ContainerCreator {
    Container createContainer(double capacityLiters);
}

class PalletCreator implements ContainerCreator {
    public Container createContainer(double c) { return new Pallet(c); }
}

class BarrelCreator implements ContainerCreator {
    public Container createContainer(double c) { return new Barrel(c); }
}

class IBCCreator implements ContainerCreator {
    public Container createContainer(double c) { return new IBC(c); }
}

class CrateCreator implements ContainerCreator {
    public Container createContainer(double c) { return new Crate(c); }
}
