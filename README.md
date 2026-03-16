# 🏎️ Aston Martin Vision: Full-Stack Spotter App & AI Engine

A complete end-to-end machine learning architecture and native Android application designed to identify 196 different car models (with a specialized UI trigger for Aston Martins) in real-time. 

This repository is a **Monorepo** containing both the native mobile frontend and the custom PyTorch/FastAPI backend.

## 🧠 System Architecture

Instead of running a heavy neural network locally on a mobile device, this project utilizes a high-performance Client-Server architecture over a local network:

1. **The Frontend (Android/Kotlin):** A native CameraX application built with Jetpack Compose. It captures high-resolution frames, encodes them as Multipart files, and transmits them asynchronously to the server.
2. **The Backend (Python/FastAPI):** A lightning-fast web server that acts as the bridge. It receives the image, applies mathematical center-crop transformations, and feeds it into the neural network.
3. **The AI Engine (PyTorch):** A custom-trained ResNet50 Convolutional Neural Network. Through Transfer Learning, the final layer was modified and trained on the Stanford Cars Dataset to accurately classify 196 distinct vehicle models.

## 🛠️ Tech Stack
* **Frontend:** Kotlin, Jetpack Compose, CameraX, OkHttp, Coroutines
* **Backend:** Python, FastAPI, Uvicorn
* **Machine Learning:** PyTorch, Torchvision, PIL
* **Dataset:** Stanford Cars Dataset (16,000+ images via Kaggle)
* **Hardware:** Trained locally on an NVIDIA GeForce RTX 4050 Laptop GPU using CUDA.

---

## 🚀 How to Run the Project

*Note: To keep the repository lightweight, the 1.8GB dataset and the heavy `.pth` neural network weights are excluded via `.gitignore`. You must train the brain locally before starting the server.*

### Part 1: Train the AI and Boot the Server
1. Clone this repository to your local machine.
2. Create a Python virtual environment and install the dependencies:
   ```bash
   pip install torch torchvision torchaudio fastapi uvicorn python-multipart pillow scipy

   Download the Stanford Car Dataset from Kaggle and extract the car_data folder into the root directory.

    Run the deep learning pipeline to train the model on your GPU:
    Bash

    python build_brain.py

    Once aston_martin_weights.pth is generated, ignite the API server:
    Bash

    uvicorn server:app --host 0.0.0.0 --port 8080

Part 2: Connect the Android App

    Open the AstonMartinOutlet4 folder in Android Studio.

    Open your PC's terminal and run ipconfig (Windows) or ifconfig (Mac/Linux) to find your local IPv4 address.

    Open CloudVisionEngine.kt in Android Studio and update the API URL to match your server's IP:
    Kotlin

    private const val URL = "http://YOUR_IPV4_ADDRESS:8080/predict"

    Build and run the app on a physical Android device connected to the same Wi-Fi network as the server.

    Point the camera at a car, hit "Analyze Target", and let the AI do the heavy lifting!

## ✨ Application Features
* **AI-Powered Optical Recognition:** Instantly classifies vehicles from a live CameraX feed using a custom-trained ResNet50 model.
* **Dynamic UI Recomposition:** The Jetpack Compose interface reacts seamlessly to server responses. If an "Aston Martin" is detected, the scanner overlay shifts to a branded green theme and reveals a quick-action FAB.
* **Direct Configurator Routing:** One-tap navigation from a successful scan straight to the official Aston Martin web configurator to build the detected model.
* **Client-Server Edge Processing:** Offloads heavy matrix calculations from the mobile device to a dedicated local GPU server via OkHttp, keeping the Android app lightweight and battery-efficient.

## 🚧 Upcoming Features & Roadmap
* **Live Telemetry Dashboard (In Development):** A real-time vehicle telemetry screen is currently in the pipeline. This module is being engineered using **Jetpack Compose Interoperability**, allowing complex, high-performance legacy data-visualization components and native hardware sensor streams to render smoothly inside the modern, declarative Compose UI.
