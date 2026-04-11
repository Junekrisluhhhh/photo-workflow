# June Chrysler L. Mangyao - Photo Portfolio

A responsive photo portfolio application built with Spring Boot, featuring photo upload, categorization, and EXIF metadata display.

## ☁️ Cloudinary Setup

This application uses Cloudinary for cloud-based photo storage. You'll need a Cloudinary account to store and serve your photos.

### Step 1: Create Cloudinary Account
1. Go to [cloudinary.com](https://cloudinary.com) and sign up for a free account
2. Verify your email and log in to your dashboard

### Step 2: Get Your Cloudinary Credentials
1. In your Cloudinary dashboard, go to "Account" → "Settings"
2. Note down your:
   - **Cloud Name** (found in the "Account" section)
   - **API Key** (found in the "API Keys" section)
   - **API Secret** (found in the "API Keys" section)

### Step 3: Configure Environment Variables
Add these to your Railway environment variables (or local .env file):

```
CLOUDINARY_CLOUD_NAME=your_cloud_name_here
CLOUDINARY_API_KEY=your_api_key_here
CLOUDINARY_API_SECRET=your_api_secret_here
```

## 🚀 Deployment to Railway

### Prerequisites
- GitHub account
- Railway account (https://railway.app)

### Step 1: Prepare Your Repository
1. Push your code to GitHub:
   ```bash
   git add .
   git commit -m "Ready for deployment"
   git push origin main
   ```

### Step 2: Deploy to Railway
1. Go to [Railway.app](https://railway.app) and sign in
2. Click "New Project" → "Deploy from GitHub repo"
3. Select your photo-workflow repository
4. Railway will automatically detect it's a Java/Spring Boot project

### Step 3: Configure Environment Variables
In your Railway project dashboard:

1. Go to "Variables" tab
2. Add these environment variables:

   ```
   ADMIN_USERNAME=june
   ADMIN_PASSWORD=your_secure_password_here
   ```

   **⚠️ IMPORTANT:** Choose a strong password! This will be your login credentials.

### Step 4: Deploy
1. Railway will automatically build and deploy your app
2. Once deployed, you'll get a URL like: `https://your-app-name.up.railway.app`
3. Visit the URL and login with:
   - Username: `june`
   - Password: The password you set in environment variables

### Step 5: Upload Photos
1. Login to your deployed app
2. Use the "Owner Dashboard" to upload photos
3. Categorize them as Street, Portrait, Wildlife, Landscape, or Festival

## 🔒 Security Notes

- **Passwords are NOT in your code** - they're stored as environment variables
- **Database is in-memory** - photos will persist during the session but reset on restart
- **For permanent storage**, consider upgrading to Railway's PostgreSQL database

## 🛠️ Local Development

To run locally:
```bash
./mvnw spring-boot:run
```

Set environment variables:
```bash
export ADMIN_USERNAME=june
export ADMIN_PASSWORD=your_password
```

## 📁 Project Structure

- `src/main/java/` - Java source code
- `src/main/resources/templates/` - Thymeleaf templates
- `src/main/resources/static/` - CSS, JS, images
- `src/test/` - Unit tests

## 🧪 Testing

Run tests:
```bash
./mvnw test
```

## 📝 Features

- 📸 Photo upload with EXIF metadata extraction
- 🏷️ Category-based filtering (Street, Portrait, Wildlife, Landscape, Festival)
- 📱 Responsive design for all devices
- 🔐 Secure admin login
- 🖼️ Full-screen photo viewing with metadata
- 🎨 Dark theme UI