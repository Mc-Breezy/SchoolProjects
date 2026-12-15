#!/bin/bash
#Bryson Lewis; CSE224; Oct 24th, 2025; HW4
#Description: A classic stick program where the user must enter 15 or more sticks for the
#initial pile. The user can pick between 1 to 4 sticks to remove from the pile, any more
#or less is considered an illegal move. If the user commits two illegal moves, the game
#ends. The computer follows a simple algorithm and only takes the remaining amount
#of sticks modulo 5.

#Function declaration and defition
function printSticks
{
  #Create an index
  index=0

  #While the index is less than the value of $1, which should be the stick pile count
  while [[ $index -lt $1 ]]
  do
    #Print out one pipe (|). The -n switch is used to make sure that no newline is appended
    echo -n "|"
    #Increment the index
    index=$(($index+1))
  done
  #Print the remaining stick count value for ease of access. -n keeps it on the same line
  echo -n " ($1)"
  #Print nothing to end the line
  echo
}

#Introduction message
echo "Hello there! How many sticks do you want in the pile (>=15)?"

#Variable initialization
stickcount=0
turn="player"
take=0
illegalmove=0

#Read the initial stick pile count from user
read stickcount

#If the input from the user is less than 15, loop and ask until they pick 15 or higher
while [[ stickcount -lt 15 ]]
do
  echo "That is not enough sticks! How many sticks do you want in the pile (>=15)?"
  read stickcount
done

printSticks $stickcount

#Game loop that runs while the stick pile is greater than 0
while [[ stickcount -gt 0 ]]
do
  #String comparison to see if it is the player's turn
  if [[ "$turn" == "player" ]]
  then
    #Ask how many sticks they want to take (1-4)
    echo "How many sticks do you want to take (1-4)?"
    read take

    #Check if they made an illegal move
    if [[ take -lt 1 || take -gt 4 ]]
    then
      #Increment the illegalmove counter and display a warning
      illegalmove=$(($illegalmove+1))
      echo "That is an illegal move! Warning #: $illegalmove"

      #If the user has made two consecutive illegal moves, then exit the program
      if [[ $illegalmove -ge 2 ]]
      then
        echo "Too many consecutive illegal moves, goodbye!"
	      exit
      fi
    else
      #Check if the amount of sticks being taken is greater than the remaining pile
      #If it is greater, set the amount of sticks to take to the remaining pile 
      if [[ $take -gt $stickcount ]]
      then
        take=$stickcount
      fi

      #Remove the amount chosen from the stick pile
      stickcount=$(($stickcount-$take))

      #Check if the stickcount is greater than 0, if it is, the game is still going
      if [[ $stickcount -gt 0 ]]
      then
        #Change turns
        turn="computer"
        #Print the amount of sticks
        printSticks $stickcount
      fi

      #Reset illegal move counter after a legal move
      illegalmove=0
    fi
  else
    #Determine how many sticks to take, the given algorithm was n mod 5
    take=$((stickcount%5))

    #Check if the amount of sticks being taken is 0 and make it 1
    if [[ $take -eq 0 ]]
    then
      take=1
    fi

    #Subtract the amount to take from the amount in the pile
    stickcount=$(($stickcount-$take))
    
    #Print how many sticks the computer took from the pile
    echo "I took $take sticks from the pile"

    #Check if the stickcount is greater than 0. 
    #If it is, print the sticks and change the turn
    if [[ $stickcount -gt 0 ]]
    then
      #Call the printSticks function and pass in the value of stickcount
      printSticks $stickcount
      #Change current turn
      turn="player"
    fi
  fi
done

echo "The winner of the game is the $turn"
