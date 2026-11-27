package com.example.ia_amalina_cdcs2515a_bill_estimator;

public class BillCalculator {

    // Total charges based on the block rates (RM per kWh)
    public static double totalCharge(int kwh) {
        double total = 0;
        int left = kwh;

        int block1 = Math.min(left, 200);   // first 200 kWh -> 21.8 sen
        total += block1 * 0.218;
        left -= block1;

        int block2 = Math.min(left, 100);   // next 100 kWh -> 33.4 sen
        total += block2 * 0.334;
        left -= block2;

        int block3 = Math.min(left, 300);   // next 300 kWh -> 51.6 sen
        total += block3 * 0.516;
        left -= block3;

        total += left * 0.546;              // 601 kWh onwards -> 54.6 sen

        return total;
    }

    // Final cost = total - (total * rebate%)
    public static double finalCost(double total, int rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }
}