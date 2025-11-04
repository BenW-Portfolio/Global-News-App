# Global-News-App

Global News App Project Summary

Global News is an Android application designed to aggregate and display news articles from a wide array of international sources. Powered by the newsapi.org RESTful API, this app allows users to view top headlines by category, perform targeted searches for specific terms, filter news by source, and explore local news by selecting locations on an interactive world map. This project serves as a comprehensive demonstration of modern Android development practices, including building UIs with Jetpack Compose, managing user data with SharedPreferences, consuming RESTful APIs, handling asynchronous operations, and integrating third-party services like the Google Maps SDK. The final product will be a robust, user-friendly news client that handles network requests, data persistence, and error conditions gracefully.

Core Features

    User Authentication: A secure login screen to start the app experience.

    Term-Based Search: Search for news articles containing specific keywords.

    Top Headlines: Browse the latest top headlines, filterable by categories like business, technology, and health.

    Local News Map: An interactive map to discover news relevant to specific geographic locations.

    Source Filtering: Refine searches by selecting from a list of indexed news sources.

    Web View Integration: Open full articles seamlessly in an external web browser.

Getting Started Prerequisites

    Android Emulator/Device: An emulator is highly recommended for testing on various screen sizes and Android versions.

    Google Maps API Key:

        Create a free project on the Google Cloud Console.

        Enable the Maps SDK for Android under APIs & Services -> Library.

        Generate an API Key.

    News API Key:

        Register for a free developer account at newsapi.org to get an API key.

        Rate Limit: The free tier has a limit of 500 requests per day. If you exceed this, consider creating a second account for an additional key.

Project Requirements

Feature	Description
Loading Indicators	Display a ProgressBar or similar loading indicator during network operations. Disable relevant UI elements (e.g., buttons) to prevent duplicate actions.
Error Handling	The app must not crash on network errors or other exceptions. Display a user-friendly error message (e.g., a Toast or Dialog) instead.
String Resources	Use string resources for all user-facing text to support internationalization and maintainability.
API Keys	API keys must be stored securely and excluded from version control.
Language Filtering	All API calls should request English-language articles (language=en or country=us). For an advanced implementation, you can dynamically use the device's current locale.


UI & Activity Flow

The application must consist of at least the following six screens (Activities/Composables):

    Login Screen: The app's entry point. Includes a logo, username/password fields, and a login button.

        The password input must be masked.

        The login button is disabled unless the username is at least 5 characters and the password is at least 8 characters (no spaces).

    Main Search Screen: The central navigation hub. Provides options to:

        Search for articles by a specific term.

        Navigate to the map to view local news.

        Navigate to view top headlines by category.

    Top Headlines Screen: Displays a paged list of top articles, filterable by category.

    Maps Screen: Renders a world map where users can select a location to view "local" news.

    Sources Screen: Allows users to optionally filter a search by a specific news source and category.

    Results Screen: Displays the final list of news articles from a search.

Detailed Screen Requirements
1. Main Search Screen

    Search Input: A TextField for the user to enter a search term.

    Button States: The "Search" button must be disabled if the search term input is empty.

    Navigation: Buttons to navigate to the "Local News" (Maps) and "Top Headlines" screens.

    Data Persistence: The last entered search term must be saved and pre-populated the next time the app launches.

2. Top Headlines Screen

    Category Filter: Use a dropdown menu (Spinner or composable equivalent) to select a news category (e.g., "business," "technology").

    Networking: Automatically fetch and display top headlines for the selected category.

    Data Persistence: The last selected category must be saved and restored on the next app launch.

    Paging:

        Implement "Next" and "Previous" buttons to navigate through pages of results.

        Display the current page status (e.g., "Page 1 of 5").

        Disable the "Previous" button on page 1 and the "Next" button on the last page.

        The free tier is limited to 100 results (5 pages). Your UI should not allow users to request page 6 or higher.

        Selecting a new category should reset the list and pagination to page 1.

        Do not use the pageSize parameter or fetch all pages at once.

3. Maps Screen

    Map Rendering: Display an interactive world map using the Google Maps SDK.

    Location Selection: The user can long-press on the map to drop a pin. The camera should pan and zoom to the selected location.

    "Local News" Search:

        Use the Geocoder to get a geographic name (e.g., state, country) from the selected coordinates.

        Perform a search using the "Everything" API for articles containing that location name in their title.

    UI Overlay: Display the resulting news articles in a list on the same screen (e.g., in a bottom sheet or overlay) for easy browsing.

    Data Persistence: The last selected map location and its corresponding news results should be saved and restored on app launch.

4. Source Selection Screen

    Context Display: Show the search term entered on the previous screen (e.g., "Search for: 'Android'").

    Category Filter: Provide a dropdown to filter the list of available news sources by category.

    Source List: Fetch and display a list of news sources for the selected category using the Sources API.

    Navigation:

        Clicking a source proceeds to the Results screen, filtering the search by that source.

        A "Skip" button allows the user to proceed to the Results screen without filtering by source.

5. Results Screen

    Title: Clearly indicate what was searched for (e.g., "Results for 'Android' from TechCrunch").

    Networking: Use the "Everything" API to fetch articles matching the search term (and optional source filter).

    Display: Show results in a clear, scrollable list.

Article Display (Applies to all screens showing articles)

Each article in a list must display:

    Article Title

    Source Name

    Content Snippet/Description

    Thumbnail Image

    Functionality: Tapping an article must open its full URL in an external web browser.

    Graceful Handling: Your UI should handle cases where fields like description or urlToImage are missing or null without crashing.
