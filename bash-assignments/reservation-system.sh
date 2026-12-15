#!/bin/bash
#Team Members: Bryson Lewis

#The following functions were coded in a different file and pasted in to make it a single file

#########Functions#########

#Function that clears the screen and exits the program after showing a msgbox
function show_closing
{
	clear
	dialog --msgbox "Thanks for stopping by!" 0 0
	clear
	exit
}

#Show a warning popup when the user picks an invalid date
function show_date_warning
{
	dialog --msgbox "Cannot pick a date in the past" 0 0
}

#Show a warning popup when the user does not pick a city
function show_city_warning
{
	dialog --msgbox "Please pick a valid city" 0 0
}

#Function that checks if a date is before or after a second date. (True = param one is after param two, False = param one is before param two)
#Function takes 2 parameter
#The parameter is a date in the format day/month/year
function compare_dates
{
	#Sanity check to make sure there are only two parameters passed
	if [[ $# -ne 2 ]]
	then
		dialog --msgbox "Error: Parameter count for compare_dates does not match!" 0 0
		exit
	fi

	#Access second parameter date and split it into variables
	future_date=$2
	future_day=$(echo $future_date | awk -F/ '{print $1}')
	future_month=$(echo $future_date | awk -F/ '{print $2}')
	future_year=$(echo $future_date | awk -F/ '{print $3}')

	#Access first parameter and split it into variables
	comparison_date=$1
	comparison_day=$(echo $comparison_date | awk -F/ '{print $1}')
	comparison_month=$(echo $comparison_date | awk -F/ '{print $2}')
	comparison_year=$(echo $comparison_date | awk -F/ '{print $3}')

	#Check if the first date year is less than the future year
	if [[ $comparison_year -lt $future_year ]]
	then
		echo "False"
	elif [[ $comparison_year -eq $future_year ]] #Check if the years are equal
	then
		if [[ $comparison_month -lt $future_month ]] #Check if the first month is less than the future date
		then
			echo "False"
		elif [[ $comparison_month -eq $future_month ]] #Check if the months are the same
		then
			if [[ $comparison_day -lt $future_day ]] #Check if the first day is less than the future day
			then
				echo "False"
			else
				echo "True"
			fi
		else
			echo "True"
		fi
	else #First year is greater than the second which should return true
		echo "True"
	fi
}

#########Program#########

answer=-1

#Ask for the name from the user
name=$(dialog --cancel-label "Exit" --title "Enter Name" --inputbox "What is your name?" --output-fd 1 0 0)

#Read the status of the last line to see if they exited the program
answer=$?

#User clicks 'exit'
if [[ $answer -eq 1 ]]
then
	show_closing
fi

#Turn name into lower case for comparison
name=$(echo $name | tr A-Z a-z)
clear

#Holds all reservations except the current name if it exists
file_info=""

#Loop through the res.txt file line-by-line
while read line
do
	#Pipe the line into awk with the separator as '|' and check if the first field is the same as the entered name
	if [[ $(echo $line | awk -F '|' '{print $1}') == $name ]]
	then
		dialog --yesno "A reservation has already been made in the name: $name. Do you want to replace it?
		\nEntry:\n$(echo $line | sed 's/ /-/g')" 0 0

		if [[ $? -eq 1 ]]
		then
			show_closing
			exit
		fi
	else
		file_info="$file_info $line\n"
	fi
done < res.txt

#Declare associative list for cities
declare -A city
city[a]="a 'Los-Angeles' off"
city[b]="b 'Chicago' off"
city[c]="c 'Seattle' off"
city[d]="d 'Portland' off"
city[e]="e 'New-York-City' off"
city[f]="f 'San-Francisco' off"
city[g]="g 'Olympia' off"

#City command arguments for dialog ouput
city_count=0
city_cmd=""
#Loop through all of the keys in the associative array
for key in ${!city[@]}
do
	city_cmd="$city_cmd ${city[$key]}"
	city_count=$(($city_count+1))
done

#Ask for departure city
stall=1

#Stall the program in a loop to track whether or not the user wants to exit
while [[ $stall -eq 1 ]]
do
	#Ask for city through dialog prompt
	departure_city_key=$(dialog --output-fd 1 --title "Choose Return City" --radiolist "Where are you departing from?" 0 0 $city_count $city_cmd)

	#Track the status of the last command
	answer=$?
	#Check for cancel
	if [[ $answer -eq 1 ]]
	then
		#Ask for confirmation
		dialog --yesno "Are you sure you want to exit?" 0 0
		#Read command status
		answer=$?
		if [[ $answer -eq 0 ]]
		then
			show_closing
			stall=0
		else
			continue
		fi
	else
		#Check for no status input
		if [[ $departure_city_key != "" ]]
		then
			stall=0
		else
			show_city_warning
			continue
		fi
	fi
done

#Pipe the value, from the key from the dialog, into awk and replace dashes with spaces
departure_city=$(echo ${city[$departure_city_key]} | awk '{print $2}' | sed "s/'//g" | sed 's/-/ /g')

#Ask for arrival city
city_cmd=""
city_count=0

for key in ${!city[@]}
do
	if [[ $key == $departure_city_key ]]
	then
	  continue
	else
	  city_cmd="$city_cmd ${city[$key]}"
	  city_count=$(($city_count+1))
	fi
done

#Stall the program again while asking for the arrival city/destination
stall=1
while [[ $stall -eq 1 ]]
do
	#Show dialog prompt
	arrival_city_key=$(dialog --output-fd 1 --title "Choose Destination" --radiolist "Where are you arriving at?" 0 0 $city_count $city_cmd)
	#Read last line status
	answer=$?
	if [[ $answer -eq 1 ]]
	then
		#Ask for confirmation and read the status
		dialog --yesno "Are you sure you want to exit?" 0 0
		answer=$?
		if [[ $answer -eq 0 ]]
		then
			show_closing
			stall=0
		else
			continue
		fi
	else
		if [[ $arrival_city_key != "" ]]
		then
			stall=0
		else
			show_city_warning
			continue
		fi
	fi
done

#Pipe into awk and sed to isolate the city name 
arrival_city=$(echo ${city[$arrival_city_key]} | awk '{print $2}' | sed "s/'//g" | sed 's/-/ /g')

#Ask for the date the traveler is leaving on
#Calendar Format day/month/year | Field Separator "/"
current_date=$(date +"%d/%m/%Y")

#Stall the program again
stall=1
while [[ $stall -eq 1 ]]
do
	#Show dialog prompt
	leaving_date=$(dialog --output-fd 1 --title "Departure Date" --calendar "When are you leaving?" 0 0)
	#Read last line status
	answer=$?

	if [[ $answer -eq 1 ]]
	then
		#Show dialog prompt
		dialog --yesno "Are you sure you want to exit?" 0 0
		#Read last command status
		answer=$?
		if [[ $answer -eq 0 ]]
		then
			show_closing
			stall=0
		else
			continue
		fi
	fi

	#Call compare_dates function that compares two dates and sees if parameter 1 is after parameter 2
	output=$(compare_dates $leaving_date $current_date)
	if [[ $output == "False" ]]
	then
		show_date_warning
		continue
	else
		stall=0
	fi
done

#Stall program for retrieving the return date
stall=1
while [[ $stall -eq 1 ]]
do
	#Show dialog gui
	returning_date=$(dialog --output-fd 1 --title "Return Date" --calendar "When are you returning?\nDeparture Date: $leaving_date" 0 0)
	#Read last command status
	answer=$?

	if [[ $answer -eq 1 ]]
	then
		dialog --yesno "Are you sure you want to exit?" 0 0
		answer=$?

		if [[ $answer -eq 0 ]]
		then
			show_closing
			stall=0
		else
			continue
		fi
	fi

	#Call to compare_dates function but this time with the returning date and departure date
	output=$(compare_dates $returning_date $leaving_date)
	if [[ $output == "False" ]]
	then
		dialog --msgbox "Please pick a return date after departure" 0 0
		continue
	else
		stall=0
	fi
done

#Stall the program to ask for the number of bags
stall=1
while [[ $stall -eq 1 ]]
do
	#Show the dialog box
	number_of_bags=$(dialog --output-fd 1 --title "Bags" --inputbox "How many bags are you bringing? (Please enter a number)" 0 0)
	#Read the command status
	answer=$?

	#Pipe the input into sed to erase spaces to help determine if the string is a number
	number_of_bags=$(echo $number_of_bags | sed 's/ /-/g')

	#Check if the user cancels
	if [[ $answer -eq 1 ]]
	then
		dialog --yesno "Are you sure you want to exit?" 0 0
		answer=$?

		if [[ $answer -eq 0 ]]
		then
			show_closing
			stall=0
		else
			continue
		fi
	fi

	#Check if number_of_bags is a number
	#$((x)) is used with number arithmetic and so is -eq
	if [[ $number_of_bags =~ ^[0-9]+$ ]]
	then
		stall=0
	else
		dialog --msgbox "Please enter a valid number." 0 0
		continue
	fi
done

#Piece all of the information together
correct_info=$(dialog --output-fd 1 --title "Confirmation" --yesno "Is the following information correct?\nName: $name\nNumber of Bags: $number_of_bags\nDeparture Date: $leaving_date\nDestination City: $arrival_city\nReturn Date: $returning_date\nReturn City: $departure_city" 0 0)

#Check whether the information is correct
answer=$?

if [[ $answer -eq 0 ]]
then
	#Write to res.txt
	entry="$name|$number_of_bags|$leaving_date|$arrival_city|$returning_date|$departure_city"
	echo -e "$file_info $entry" | sed 's/^ //' > res.txt
else
	dialog --msgbox "Please re-enter your information in the form!" 0 0
	exit
fi

dialog --msgbox "Thank you for stopping by!" 0 0

clear
