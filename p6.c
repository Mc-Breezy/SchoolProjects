#include<stdio.h>

#define TRUE 1
#define FALSE 0

int get_string_size(const char str[]);
void make_copy_of_string(const char str[], char str_copy[]);
void keep_chars(char str[]);
void convert_upper_to_lower_case(char str[]);
_Bool is_palindrome(char str[]);

int main(void)
{
	char input[101];
	printf("Enter a phrase for palindrome checking: \n");

	fgets(input, 101, stdin);
	
	//printf("Input|%s\n", input);

	if (is_palindrome(input))
		printf("The phrase: %s\nIs a palindrome!\n", input);
	else
		printf("Your phrase: %s\nIs not a palindrome!\n", input);
}

void make_copy_of_string(const char str[], char str_copy[])
{
	int i = 0;
	while (str[i] != '\0' && str[i] != '\n')
	{
		str_copy[i] = str[i];
		i++;
	}
	str_copy[i] = '\0';
	//printf("Copy|%s\n", str_copy);
}

void keep_letters(char str[])
{
	int i = 0; //Integer used to go through array
	int j = 0; //Integer used to re-organize array
	while (str[i] != '\0')
	{
		if (('A' <= str[i] && str[i] <= 'Z') || ('a' <= str[i] && str[i] <= 'z'))
		{
			str[j] = str[i];
			i++;
			j++;
		}
		else
		{
			i++;
		}
	}

	str[j] = '\0';
	//printf("KeepLetters|%s\n", str);
}

void convert_upper_to_lower_case(char str[])
{
	int i = 0;
	while (str[i] != '\0')
	{
		if (str[i] >= 'A' && str[i] <= 'Z')
		{
			str[i] += 32;
		}
		i++;
	}

	//printf("LowerCase|%s\n", str);
}

int get_string_size(const char str[])
{
	unsigned int size = 0;
	while (str[size] != '\0')
	{
		size++;
	}
	
	//printf("Size|%u\n", size);
	return size;
}

_Bool is_palindrome(char str[])
{
	int string_size, test_case;
	char input_copy[101];
	make_copy_of_string(str, input_copy); //Make a copy of the input
	keep_letters(input_copy); //Keep only letters
	convert_upper_to_lower_case(input_copy); //Convert string to lowercase

	string_size = get_string_size(input_copy); //Get size of string without null terminator
	for (int i = 0; i < string_size; i++)
	{
		test_case = string_size - (i + 1); //Used to iterate through the string in reverse
		if (input_copy[i] != input_copy[test_case]) //If any case does not match then the phrase is not a palindrome
			return FALSE;
		//printf("%c (%d)\n", input_copy[i], i);
		//printf("%c\n", input_copy[string_size - (i + 1)]);
	}
	
	return TRUE;
}
