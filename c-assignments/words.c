//standard include 
#include<stdio.h>
#include<stdlib.h>
#include<ctype.h>

//define true and false for isFile
#define FALSE 0
#define TRUE 1

//create an enum for state values; typedef allows for it to be renamed and I don't have to declare it like "enum searchstate var"
typedef enum searchstate
{
  INSIDE_WORD,
  LOOKING_FOR_WORD
} SearchState;

//function prototype
void readFile(char *filePath, int isFile);

int main(int charc, char **charv)
{
  //if there are no command-line arguments, use stdin
  if (charc == 1)
    readFile("", FALSE);
  else
  {
    for (int i = 1; i < charc; ++i)
    {
      readFile(charv[i], TRUE);
    }
  }

  return 0;
}

//function definition
void readFile(char *filePath, int isFile)
{
  // declare a file pointer; if it is a file, call fopen, otherwise use stdin
  FILE *fp = isFile ? fopen(filePath, "r") : stdin;
  //variables
  int lines = 0, characters = 0, words = 0, c = 0;

  SearchState state = LOOKING_FOR_WORD;

  //if the file pointer is null, return an error
  if (fp == NULL)
  {
    printf("Could not open file at path: %s\n", filePath);
    return;
  }

  //loop through the file, reading it character by character
  while (EOF != (c = fgetc(fp)))
  {
    //if the current character equals a newline, increment the lines variable
    if (c == '\n')
      lines++;
    
    //if the state is equal to looking for a word and it is not a whitespace then there is a new word
    if (state == LOOKING_FOR_WORD && !isspace(c))
    {
      //set new state
      state = INSIDE_WORD;
      words++;
    }
    else if (state == INSIDE_WORD && isspace(c)) //if the current state is inside a word and there is a space (the end of the word has been reached)
    {
      state = LOOKING_FOR_WORD;
    }

    characters++;
  }

  if (isFile)
  {
    //if a file was opened, close it
    fclose(fp);
    //print result
    printf("%s: Lines: %d, Words: %d, Characters: %d\n", filePath, lines, words, characters);
  }
  else
  {
    //print result
    printf("Lines: %d, Words: %d, Characters: %d\n", lines, words, characters);
  }
}
