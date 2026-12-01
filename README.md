# Electricity Bill Estimator

A simple Android app that helps you estimate your monthly electricity bill and keep a record of it.

I made this for my ICT602 (Mobile Technology and Development) individual assignment.

## What the app does

- Pick a month, enter how many units (kWh) you used, and choose a rebate.
- The app shows your total charges and the final cost after the rebate.
- Every result can be saved on your phone, so you can look at it again later.
- In the records page you can view, update or delete any saved bill.
- There is also an About page with my details and a short guide on how to use the app.

## How the bill is worked out

The charges depend on how many units you use:

| Units used (kWh) | Rate per kWh |
|------------------|--------------|
| 1 to 200         | 21.8 sen     |
| 201 to 300       | 33.4 sen     |
| 301 to 600       | 51.6 sen     |
| 601 and above    | 54.6 sen     |

For example, 150 kWh costs RM 32.70 before any rebate.

After that, the rebate (0% to 5%) is taken off the total to get your final cost.

## How to use it

1. Tap **Calculate Bill** on the main page.
2. Choose the month.
3. Type the units you used (1 to 1000 kWh).
4. Slide the rebate from 0% to 5%.
5. Tap **Calculate** to see the total charges and the final cost.
6. Tap **Save** to keep the result.
7. Tap **View Records** (or **Bill Record** on the main page) to see all your saved months.
8. Tap a month, then choose **View**, **Update** or **Delete**.

## Built with

- Java
- Android Studio
- SQLite (data is saved locally on the phone, no internet needed)

## About me

- **Name:** NURAMALINA BINTI HAMILUDDIN
- **Student ID:** 2024206608
- **Class:** CDCS2515A
- **Course:** ICT602 - Mobile Technology and Development
- **University:** UiTM

## Demo video

YouTube link: https://youtu.be/GFHrGppGTB8

## Copyright

(c) 2026 Amalina Hamiluddin. All rights reserved.
