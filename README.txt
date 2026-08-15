SMART GEO LANDMARKS
===================

1. PROJECT OVERVIEW
-------------------
SmartGeoLandmarks is an Android application for discovering, viewing, visiting,
and managing geographic landmarks. The application communicates with a remote
landmark API and uses the user's GPS location when visiting or creating
landmarks.

The application was developed using Kotlin and Jetpack Compose. It supports
landmark browsing, map visualization, GPS-based visits, asynchronous visit
processing, landmark creation, soft deletion/restoration, local activity
history, offline handling, and background processing.

2. FEATURES IMPLEMENTED
-----------------------
- Fetch and display landmarks from the API.
- Display landmark title, image, and score.
- Sort landmarks by score.
- Filter landmarks using a minimum score.
- Display landmarks on a map centered on Bangladesh.
- Show landmark details when a map marker is selected.
- Use marker colors to represent landmark scores.
- Obtain the user's current GPS location.
- Visit a landmark using the current GPS position.
- Submit visit requests and receive a job_id.
- Poll get_job_status until processing completes.
- Display the calculated visit distance.
- Show visit success/failure messages.
- Store completed visit activity locally.
- Add landmarks using title, latitude, longitude, and image.
- Automatically obtain the current GPS location when requested.
- Upload landmark images using multipart/form-data.
- Soft-delete landmarks.
- Restore soft-deleted landmarks.
- Hide deleted landmarks from the normal list.
- Handle API/network errors without crashing.
- Cache landmark data locally for offline viewing.
- Queue visit work when connectivity is unavailable.
- Use WorkManager for constrained background processing.
- Retry background work using backoff.
- Synchronize queued/background visit work when connectivity returns.
- Maintain local visit/activity history using Room.

3. API USAGE
------------
GET LANDMARKS
GET ?action=get_landmarks&key=YOUR_KEY

VISIT LANDMARK
POST ?action=visit_landmark&key=YOUR_KEY

The request contains landmark_id, user_lat, and user_lon. The endpoint returns
a job_id; the application does not assume that the distance is immediately
available.

GET JOB STATUS
GET ?action=get_job_status&key=YOUR_KEY&job_id=JOB_ID

The application polls this endpoint until the job becomes done and then uses
the returned distance.

CREATE LANDMARK
POST ?action=create_landmark&key=YOUR_KEY

The application uses multipart/form-data for title, latitude, longitude, and
the image file.

DELETE LANDMARK
POST ?action=delete_landmark&key=YOUR_KEY

RESTORE LANDMARK
POST ?action=restore_landmark&key=YOUR_KEY

4. OFFLINE STRATEGY
-------------------
Fetched landmark information is cached locally so previously available data
can be displayed when the network is unavailable.

Visit/background processing uses WorkManager rather than a manual Thread or
timer. Network connectivity is a WorkManager constraint. When connectivity is
unavailable, work can remain queued and is processed when the network returns.

The background workflow is:
1. Submit the visit when network access is available.
2. Receive the server-generated job_id.
3. Poll get_job_status in the background.
4. Wait while the job is pending.
5. Store the completed visit and distance locally when done.
6. Retry failed work using WorkManager backoff.

5. ARCHITECTURE USED
--------------------
The application follows an MVVM-style layered architecture.

UI:
- Jetpack Compose screens

ViewModels:
- Manage UI state and user actions.

Repository:
- LandmarkRepository provides the data-access layer.

Remote API:
- Retrofit and LandmarkApiService handle HTTP communication.

Local storage:
- Room stores local visit/activity information and offline-related data.

Background processing:
- WorkManager handles constrained background visits, polling, queued work,
  and retry/backoff.

6. CHALLENGES FACED
-------------------
- Implementing the asynchronous visit workflow using job_id and
  get_job_status.
- Moving polling to WorkManager without blocking the UI thread.
- Handling unreliable network connectivity and background retries.
- Implementing multipart image upload correctly.
- Obtaining GPS location and handling permissions.
- Implementing score sorting and minimum-score filtering.
- Implementing soft delete and restore behavior.
- Handling API/network errors with meaningful messages.
- Fixing Compose scrolling and navigation-bar spacing.
- Maintaining local visit history.

7. SUBMISSION STRUCTURE
-----------------------
project-root/
|
|-- app/
|   |-- src/
|   |-- ...
|
|-- Ai_usage.txt
|
|-- README.txt

Do not submit the generated app/build/ directory.

8. TESTING
----------
The implemented features were tested during development, including landmark
listing, sorting/filtering, map display, landmark creation, image upload,
GPS-based visiting, asynchronous visit processing, delete/restore behavior,
activity history, offline/background processing, and error handling.

9. TECHNOLOGIES
---------------
- Kotlin
- Android
- Jetpack Compose
- MVVM
- Retrofit
- Room
- WorkManager
- Google location services
- Coil
