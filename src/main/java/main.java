import java.util.Arrays;

void printKnapsackGrid(int[][] grid) {
    for (int[] item : grid)
        IO.println(Arrays.toString(item));
}

int getMaxProfit(Item[] items, int capacity) {
    var maxProfit = 0;

    var consumedCapacity = 0;

    if (items[items.length - 1].weight() <= capacity) {
        maxProfit += items[items.length - 1].profit();
        consumedCapacity += items[items.length - 1].weight();
    }

    var temp = new ArrayList<>(Arrays.stream(Arrays.copyOfRange(items, 0, Integer.max(items.length - 1, items.length - 2))).toList());
    while (!temp.isEmpty()) {
        var maxProfitItem = temp.getFirst();

        for (var i = 1; i < temp.size(); i++) {
            if (temp.get(i).profit() > maxProfitItem.profit()) {
                maxProfitItem = temp.get(i);
            }
        }

        if (maxProfitItem.weight() <= capacity - consumedCapacity) {
            maxProfit += maxProfitItem.profit();
            consumedCapacity += maxProfitItem.weight();
        }

        temp.remove(maxProfitItem);
    }

    return maxProfit;
}

void main() {
    var items = new Item[]{new Item(3, 50), new Item(2, 40), new Item(4, 70), new Item(5, 80), new Item(1, 10)};
    var maxCapacity = 7;

    var knapsackGrid = new int[items.length + 1][maxCapacity + 1];

    // fill knapsack grid
    for (var item = 0; item < knapsackGrid.length; item++) {
        for (var capacity = 0; capacity < knapsackGrid[item].length; capacity++) {
            if (item == 0 || capacity == 0) continue;

            // get max profit that can be inserted in the capacity
            if (items[item - 1].weight() > capacity) knapsackGrid[item][capacity] = knapsackGrid[item - 1][capacity];
            else {
                var offsetItems = Arrays.copyOfRange(items, 0, item);
                var maxProfit = getMaxProfit(offsetItems, capacity);

                knapsackGrid[item][capacity] = Integer.max(maxProfit, knapsackGrid[item - 1][capacity]);
            }
        }
    }

    // print knapsack grid
    printKnapsackGrid(knapsackGrid);

    IO.println("Maximum value is " + knapsackGrid[items.length][maxCapacity]);

    var knapsackItems = new ArrayList<Item>();

    var j = knapsackGrid[0].length - 1;
    for (var i = knapsackGrid.length - 1; i > 0; i--) {
        if (knapsackGrid[i][j] > knapsackGrid[i - 1][j]) {
            knapsackItems.add(items[i - 1]);

            for (var jj = 0; jj < knapsackGrid[i].length; jj++) {
                if (knapsackGrid[i - 1][jj] == knapsackGrid[items.length][maxCapacity] - knapsackItems.stream().mapToInt(Item::profit).sum()) {
                    j = jj;
                    break;
                }
            }
        }
    }
    IO.println("Knapsack items are " + knapsackItems);
}
