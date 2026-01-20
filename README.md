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


| Status      |Description| Details                                                                                                                                                                                                                                                                                                                                                                                                                                    |
|-------------|---|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
|             | **Application** |                                                                                                                                                                                                                                                                                                                                                                                                                                            | 
| Implemented | 2 UI screens | There is more than 2 UI screens. Login, events list, event details, user profile, joined events, admin login                                                                                                                                                                                                                                                                                                                               |
| Implemented | Secure API request | Get joined event request,that is bound to the currently authenticated user. Authentication is handled using a secure, server-signed and encrypted cookie. If the cookie is modified or invalid, the server detects it during verification and rejects the request.                                                                                                                                                                         | 
| Implemented | API request with IDOR | Join event request, an attacker can be able to join as another user and the server accepts the request as successful                                                                                                                                                                                                                                                                                                                       |
| Implemented | Connection to room database | The users are saved in user table, events fetched from the api are immediately saved in the database in events table, and joined events are saved with the user who joined.                                                                                                                                                                                                                                                                |
| Impemented  | Secure storage | There is a functionality which allows the user to verify themselves in user profile screen. It takes student Id card image to verify and it is saved securely (encrypted) on the device                                                                                                                                                                                                                                                    |
|             |  |                                                                                                                                                                                                                                                                                                                                                                                                                                            | 
|             | **Security** |                                                                                                                                                                                                                                                                                                                                                                                                                                            | 
| Implemented | Unsafe storage | The application saves user credentials (username and Student ID) on the device with a very weak encryption using easy to guess key                                                                                                                                                                                                                                                                                                         |
| Implemented | Malware | This malware covertly tracks the user’s real-time location. Although it initially prompts the user to grant location permissions, the user is unaware that the application continues tracking their location in the background, even when it is not actively in use. After obtaining permission, the malware sends the device’s GPS coordinates to a remote backend server approximately every 20 seconds through automated POST requests. |
| implemented | Frida functionality | Using a custom-written Frida script, client-side security logic is bypassed at runtime. The script hooks into application methods responsible for authorization checks and forces privileged behavior (e.g. admin access or successful verification) without modifying the APK. This demonstrates how runtime instrumentation can override application logic dynamically and highlights the limitations of client-side security controls.  |
| implemented | Detect root and block functionality| The application detects whether the device is rooted using client-side file-based checks for common root and Magisk indicators. If root is detected, the app restricts login functionality and displays a warning message. This mechanism is intentionally client-side and can be bypassed using Magisk or runtime instrumentation tools, demonstrating the limitations of client-side security controls.                                  |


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
7. Root detected, login blocked screen
![](ReadmeImages/login-rootdetector.png)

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

### ![](ReadmeImages/Frida.png) Frida - Dynamtic Runtime Bypass


Detail implementation of Frida
This demonstrate how client-side security logic can be bypassed at runtime using dynamic instrumentation, without modifying the APK.

**Setup**

a rooted is used and frida-server gets deployed on the device and start with root privileges:
adb kill-server
adb start-server
adb root

adb shell
su
/data/local/tmp/frida-server &
exit

**Attack Description**

The application contains an admin panel that is protected by a client-side authorization check.
Normally, non-admin users are prevented from accessing this functionality.

Using Frida, a custom JavaScript script (admin_bypass.js) was injected at runtime to hook and override the method responsible for the admin check.
The hooked method was forced to always return true, effectively granting admin access.

Frida was attached to the running application process:
### ![](ReadmeImages/FridaAttachment.png) 

**Security Impact:**

This shows that client-side authorization logic can be bypassed dynamically and rooted devices allow powerful runtime attacks
Therefore authorization decisions must not be trusted on the client side 


**Implementation:**

The hidden admin panel is protected by a password check implemented in the HiddenAdminViewModel.
When the user presses the Unlock button, the following method is called:

* unlock(password: String)

This method performs a client-side password validation before unlocking the admin panel.

Using Frida, this method was hooked at runtime and its behavior was modified.
### ![](ReadmeImages/AdminPanel-Before.png)

After
### ![](ReadmeImages/AdminPanel-After.png)

**Frida Script**

    Java.perform(function () {
    console.log("[*] Frida attached");
    const ViewModel = Java.use(
        "be.howest.ti.mobilesecurity.campusconnect.presentation.HiddenAdminViewModel"
    );
    const originalUnlock = ViewModel.unlock;

    ViewModel.unlock.implementation = function (password) {
        console.log("[+] Admin unlock intercepted. Forcing correct password.");
        return originalUnlock.call(this, "admin123");
    };
});


Runtime instrumentation using Frida enables attackers to bypass security controls dynamically 
on rooted devices. This highlights the importance of enforcing authorization and access control on
the server side rather than relying on client-side logic.



### ![](ReadmeImages/Root.png) Root
Implementation of the detecting root and block functionality.
The application implements a client-side root detection mechanism using common file-based checks for root and Magisk indicators. 
This detection is handled in the SecurityChecks class.

implementation Location

Root detection is implemented in:

_be.howest.ti.mobilesecurity.campusconnect.core.security.SecurityChecks_

The main detection method is:

**isDeviceRooted(): Boolean**

This method performs file-based checks for well-known root indicators, including:

Presence of su binaries in common system locations and presence of Magisk-related directories

If any of these indicators are found, the device is considered rooted.

**Blocking Functionality**

* When the device is detected as rooted, the application:
* Displays a warning message to the user
* Restricts access to sensitive functionality
* Prevents normal usage until the device is considered secure
* This enforcement occurs entirely on the client side, as part of the application logic.

**Intentional Security Limitatio**

The root detection logic is intentionally incomplete. More advanced checks
(such as Build.TAGS == "test-keys") were deliberately omitted to allow bypass during security testing.

**Bypass and Security Implications**

* Because the detection is client-side:
* 
* Root indicators can be hidden using Magisk (e.g., Zygisk and DenyList)
* 
* Runtime instrumentation tools such as Frida can override the detection logic
* 
* Decompiled and recompiled APKs can remove the checks entirely


## Link to Panopto video
https://howest.cloud.panopto.eu/Panopto/Pages/Viewer.aspx?id=fa271aac-3836-4200-8953-b3d7014d4fab&start=0
(The video is lacking frida demo)

## Repositories
- Code
  - [https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-34/campusconnect]
- APK
  - [https://gitlab.ti.howest.be/ti/2025-2026/s3/mobilesecurity/students/group-34/campusconnect-apk]