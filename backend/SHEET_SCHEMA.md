# USSS Serverless Google Sheets Setup Guide

1. Create a new Google Sheet in your Google Drive named `USSS_Udvabon_Database`.
2. Create these **12 tabs** (exact spelling):
   - `Users`
   - `Content_Media`
   - `Lyrics`
   - `Notices`
   - `Chats`
   - `Applications`
   - `Complaints`
   - `Org_Settings`
   - `Popups`
   - `Links`
   - `Official_Posts`
   - `About_Content`
3. Open **Extensions -> Apps Script**, paste the contents of `backend/Code.gs`, and click **Save**.
4. Click **Deploy -> New deployment -> Web app**:
   - **Execute as:** Me
   - **Who has access:** Anyone
5. Copy the generated Web App URL (`https://script.google.com/macros/s/.../exec`).
6. Open the USSS app -> **You (আমি)** -> **Google Drive / Sheets Backend** -> paste the URL and tap **Sync Now**.
