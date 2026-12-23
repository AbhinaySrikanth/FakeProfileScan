# Fake Profile Scan

Checks 11 public details of an Instagram profile for signs of an empty or automated account.

## What it does

You look at a profile and type what you see into an Android app. A small server scores it and the app shows:

- a band: Low, Review or Elevated
- the details that moved the score most
- what you can do next

The app does not read Instagram. It does not prove that an account is fake, and it does not report anyone.

You can also tick things the profile did, such as asking for money. These can raise the band but never lower it.

## Screenshots

<p>
  <img src="screenshots/form.png" width="240" alt="The form where you type in a profile's details">
  <img src="screenshots/result.png" width="240" alt="An Elevated result for a made up bot profile">
  <img src="screenshots/history.png" width="240" alt="Saved results for made up profiles">
</p>

All profiles shown are made up.

## How it works

The 11 details are: profile picture, share of digits in the username, words in the display name, share of digits in
the display name, whether the two names are identical, bio length, external link, private account, posts, followers
and following.

- `app/`: Android app (Kotlin, Jetpack Compose).
- `backend/`: Flask API and a scikit-learn logistic regression model. `train.py` builds the model, and `features.py`
  is shared by training and the API.

The app sends the bio's length, never its text. Saved results stay on the phone.

## Results

Test set of 120 profiles, half fake, which were not used to fit or choose either model:

| Model | Mistakes | ROC AUC |
|---|---|---|
| Logistic regression (used) | 15 | 0.936 |
| Gradient boosting | 10 | 0.986 |

Gradient boosting did better on this test. The simpler model was kept anyway:

- `train.py` chooses using the training data only: it takes gradient boosting only if its cross validation ROC AUC is
  more than 0.02 higher. It was 0.975 against 0.963.
- Logistic regression can show how much each detail moved a result, and the API relies on its coefficients for that.

## How to run it

Server:

```bash
cd backend
pip install -r requirements.txt
python train.py                        # optional: trains the model again
python -m unittest discover -s tests
flask --app app run --port 5000
```

App (on Windows use `gradlew.bat`):

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

A debug build on an emulator reaches the server at `http://10.0.2.2:5000/` without any setup.

For a real phone over USB, run `adb reverse tcp:5000 tcp:5000`, then enter `http://127.0.0.1:5000` under Settings in
the app. Over Wi-Fi instead, start the server with `flask --app app run --host <computer's address> --port 5000` and
enter `http://<computer's address>:5000`, on a private network only. Plain HTTP works in debug builds only; release
builds need an HTTPS address.

## Limits

These results come from made up profiles run through the model in this repository:

| Made up profile | Score | Result |
|---|---|---|
| Real new user (`meera.k`, "Meera K"): no photo, no bio, 0 posts, 12 followers, 40 following | 0.95 | Elevated, **wrong** |
| Investment scammer (`daniel.wealth`, "Daniel Ross"): photo, 120 character bio, link, 85 posts, 12,000 followers, 400 following | 0.001 | Low, **wrong** |

- It spots empty, bot like accounts. A polished scam profile can easily pass.
- A link **lowers** the risk. That comes from the training data, where 67 of 288 genuine accounts had a link and none
  of the 288 fake ones did.
- The data is small (576 training rows), was collected in March 2019, and was labelled by hand.
- The band cut-offs (0.30 and 0.70) were chosen by hand.
- There are no user accounts and no TLS. POST requests are limited to 30 a minute per address, counted in memory by
  each server process.
- History is kept in the app's private storage and is not separately encrypted.
- The app was tried by hand on one phone (Android 16) before its screens were redesigned. The current screens have
  only been checked on an emulator. There are no automated screen tests.

## Credit

College team project, 2024. Code by Abhinay Srikanth K.

Data: [Instagram fake spammer genuine accounts](https://www.kaggle.com/datasets/free4ever1/instagram-fake-spammer-genuine-accounts)
by Bardiya Bakhshandeh, licensed [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). The files in
`backend/data/` are the author's `train.csv` and `test.csv`, unchanged apart from line endings.
