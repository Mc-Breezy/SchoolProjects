#include<stdio.h>

int main(void)
{
	int years, final_month;
	double loan_amount, monthly_payment;
	double annual_interest_rate, monthly_interest;
	double total_interest, interest_for_month;

	printf("How many years is your loan? \n");
	scanf("%i", &years); //Get the number of years for the loan from user

	final_month = 12 * years; //Get the number of the last month

	printf("Loan amount? \n");
	scanf("%lf", &loan_amount); //Get the loan amount from user
	
	printf("Annual interest rate in percent? \n");
	scanf("%lf", &annual_interest_rate); //Get the annual interest rate from user
	
	monthly_interest = (annual_interest_rate/100) / 12; //Get the monthly interest rate

	printf("Monthly payment? \n");
	scanf("%lf", &monthly_payment); //Get the monthly payment from user
	printf("\n");
	total_interest = 0;

	for(int month = 1; month <= final_month; month++)
	{
		interest_for_month = monthly_interest * loan_amount;
		total_interest += interest_for_month; //Add the interest for the month
		loan_amount -= (monthly_payment - interest_for_month);
		printf("Month (%i) interest = %0.2lf, left_over_payment = %0.2lf, balance = %0.2lf \n", month, interest_for_month, monthly_payment-interest_for_month, loan_amount);
	}

	printf("\nTotal Interest: %0.2lf\n", total_interest);
	printf("Final Balance: %0.2lf\n\n", loan_amount);

	return 0;
}
