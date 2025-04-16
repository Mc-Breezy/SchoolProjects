#include<stdio.h>

int main(void)
{
    double poundsOfOranges;
    int numberOfDrinks, numberOfYogurt;
    double costOfOranges, costOfDrinks, costOfYogurt;
    double taxOnDrinks, taxOnYogurt;
    const double tax = 0.0650;

    printf("Welcome to the store\n");
    printf("How many pounds of oranges do you have?: ");
    scanf("%lf", &poundsOfOranges);

    printf("\nHow many Energy Drinks do you have?: ");
    scanf("%d", &numberOfDrinks);

    printf("\nHow many Yogurts do you have?: ");
    scanf("%d", &numberOfYogurt);

    costOfOranges = 0.95*poundsOfOranges;
    costOfDrinks = 1.50*numberOfDrinks;
    costOfYogurt = 0.75*numberOfYogurt;

    taxOnDrinks = costOfDrinks*tax;
    taxOnYogurt = costOfYogurt*tax;

    printf("\nItem            Cost      Tax\n");
    printf("Oranges         %0.2lf    \n", costOfOranges);
    printf("Energy Drink    %0.2lf    %0.2lf\n", costOfDrinks, taxOnDrinks);
    printf("Yogurt          %0.2lf    %0.2lf\n", costOfYogurt, taxOnYogurt);

    printf("\nTotals          %0.2lf    %0.2lf\n", (costOfOranges + costOfDrinks + costOfYogurt), (taxOnDrinks + taxOnYogurt));
   
    printf("\nGrand Total:          %0.2lf\n", costOfOranges+(costOfDrinks+taxOnDrinks)+(costOfYogurt+taxOnYogurt));
    
    return 0;
}
