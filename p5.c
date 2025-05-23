#include<stdio.h>

#define TRUE 1
#define FALSE 0

_Bool is_prime(unsigned int num);

int main(void)
{
	unsigned int prime_number_to_find;
	unsigned int test_case, number_of_primes;
	
	printf("For which prime number do you want to know the value?\n");
	scanf("%u", &prime_number_to_find);
	
	number_of_primes = 0;
	test_case = 1;
	while(number_of_primes < prime_number_to_find)
	{
		test_case++;
		if (is_prime(test_case))
		{
			number_of_primes++;
		}
	}

	printf("The value of the %u (nth) prime number is %u\n", prime_number_to_find, test_case);
}

_Bool is_prime(unsigned int num)
{
	if (num == 2)
		return TRUE;

	if ((num % 2) == 0)
		return FALSE;

	for(int i = 3; i*i <= num; i+=2)
	{
		if ((num % i) == 0)
			return FALSE;
	}

	return TRUE;
}
