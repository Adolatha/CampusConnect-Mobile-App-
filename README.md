# Mobile Security project CampusConnect -  documentation

## Groupmember
1. Adolatha Uwimana
2. Farah SABRIYE
3. Ilyas DAHAJ BELGHAZOUANI
4. Oleksandr KOTKOV

## Project summary
The project is called CampusConnect. Its main purpose is to help students discover new campus events, socialize, and improve their overall campus experience. After logging in, the user is taken to a list of available events. When an event is selected, the user can view detailed information including the description, date, time, and location. The user can join any event of their choice and is then registered for it, with no limit on the number of events they can join. The app also allows users to view all the events they have joined as well as access their profile.
## Requirements
### ℹ️ Legend
- :heavy_check_mark: = Implemented
- :x: = Not implemented
- :hourglass: = Work in progress


|Status|Description|Details|
|---|---|---|
|| **Application** || 
|Implemented| 2 UI screens |There is more than 2 UI screens. Login, events list, event details, user profile, joined events, admin login|
|Implemented| Secure API request |Get joined event request,that is bound to the currently authenticated user. Authentication is handled using a secure, server-signed and encrypted cookie. If the cookie is modified or invalid, the server detects it during verification and rejects the request. | 
|Implemented| API request with IDOR |Join event request, an attacker can be able to join as another user and the server accepts the request as successful|
|Implemented| Connection to room database |The users are saved in user table, events fetched from the api are immediately saved in the database in events table, and joined events are saved with the user who joined. |
|Impemented| Secure storage |There is a functionality which allows the user to verify themselves in user profile screen. It takes student Id card image to verify and it is saved securely (encrypted) on the device |
||  || 
|| **Security** || 
|Implemented| Unsafe storage |The application saves user credentials (username and Student ID) on the device with a very weak encryption using easy to guess key |
|Implemented| Malware |This malware covertly tracks the user’s real-time location. Although it initially prompts the user to grant location permissions, the user is unaware that the application continues tracking their location in the background, even when it is not actively in use. After obtaining permission, the malware sends the device’s GPS coordinates to a remote backend server approximately every 20 seconds through automated POST requests.|
|| Frida functionality
|| Detect root and block functionality


## Overview app
Describe the implementation of the following topics.

### Screenshots
1. Login screen
![](ReadmeImages/Login-screen.png)
2. Events list screen
![](ReadmeImages/Events-list.png)
3. Event details screen
![](ReadmeImages/Event-details.png)
4. User profile screen
![](ReadmeImages/userProfile-screen.png)
5. Joined events screen
![](ReadmeImages/Myjoined-Events.png)
6. Admin login screen
![](ReadmeImages/Admin-login.png)

### ![](ReadmeImages/API.png) Secure API request
The request retrieves JSON data containing the list of events joined by the currently authenticated user in the following format:
{
"joinedEvents": [
{
"id": ,
"title": "",
"description": "",
"date": "",
"time": "",
"location": "",
"imageUrl": ""
}
]
}
and displayed on the My Events screen. 
The request is strictly bound to the logged-in user and authentication is handled using a secure, server-signed session cookie. 
Because the cookie is signed, it cannot be modified by an attacker. If someone attempts to tamper with it or change the user
identity, the server detects the invalid signature and rejects the request, returning a “Not logged in” error.
#### Secure endpoint in Intercept
![](ReadmeImages/secure-endpoint.png)
#### Make changes to the request in Intercept
![](ReadmeImages/testing-secureEndpoint.png)

### ![](ReadmeImages/API.png) API request with IDOR
Request to the server to join an event by sending JSON containing both the eventId and the userId.
Because the server trusts the userId coming from the client instead of the authenticated session, an attacker can modify the userId in the request and successfully join events on behalf of another user.
The server returns JSON in the following format and the result is reflected in the backend:
![](ReadmeImages/IDOR-endpoint.png)

### Room database
Events lists are fetched from API and saved in the database, then displayed in screen events list.
When the user logins in the credentials(username, and student ID) are stored in the database, later are displayed in user profile screen.
![](ReadmeImages/room-database.png) Login credentials
![](ReadmeImages/events-database.png) Events fetched from API

### ![](ReadmeImages/Database.png) Secure storage
There is a function of student ID verification. The student ID from the user profile(settings) screen are stored in Android’s internal storage at
/data/data/be.howest.ti.mobilesecurity.campusconnect/files/verification/student_id.enc. Sandboxed not accessible by other apps and not user readable.
![](ReadmeImages/secure-storage.png)
### ![](ReadmeImages/Database.png) Unsecure storage
Credentials used in login screen and displayed in user profile screen are stored in SharedPreferences at /data/data/be.howest.ti.mobilesecurity.campusconnect/shared_prefs/insecure_preferences.xml. The value it's self is 
encrypted using a weak hard-coded key stored directly in the application code easily gettable by reverse engineering the app.
![](ReadmeImages/Insecure-storage.png)

### ![](ReadmeImages/Notifications.png) Malware
When the user taps the “Join event” button, the app displays a normal Android location permission dialog.
The user believes this permission is required for event functionality, but in reality this action secretly triggers persistent background location tracking.
Once the user grants location permission, the app starts a foreground background service that:

1. Continuously reads the device’s GPS location
2. Sends the latitude, longitude, and logged in username to the backend through an HTTP POST request every 30 seconds posts data to http://10.0.2.2:5000/api/v1/malware/location
#### Log from location tracking
![](ReadmeImages/Malware-logcat.png)
#### Location sent to server from the client.
![](ReadmeImages/LocationSenttoServer.png)

### ![](ReadmeImages/Frida.png) Frida
Detail implementation of Frida

### ![](ReadmeImages/Root.png) Root
Implementation of the detecting root and block functionality.

## Link to Panopto video
https://

## Repositories
- Code
  - [Link to repository]
- APK
  - [Link to repository]