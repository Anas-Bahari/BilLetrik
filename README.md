# BilLetrik

An Android app that estimates a monthly electricity bill. Built with Java for ICT602 Individual Assignment 1.

## Features

- Enter the month, the electricity used (1 to 1000 kWh) and a rebate (0% to 5%, on a slider).
- See the charge for each block, the total charges and the final cost on the same page.
- Save bills in a local SQLite database. The app works offline.
- Browse the saved bills in a ListView, and tap one to view, edit or delete it.

## Rates

| Block | Rate (sen/kWh) |
| --- | --- |
| 1 – 200 kWh | 21.8 |
| 201 – 300 kWh | 33.4 |
| 301 – 600 kWh | 51.6 |
| 601 – 1000 kWh | 54.6 |

Final cost = total charges − (total charges × rebate %)

## Run it

Open the folder in Android Studio, wait for the Gradle sync to finish, then press Run. It needs Android 8.0 or newer.

## Demo video

Add your YouTube link here.
