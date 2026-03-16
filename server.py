from fastapi import FastAPI, File, UploadFile
import torch
import torch.nn as nn
from torchvision import models, transforms
from PIL import Image
import io

app = FastAPI(title="Aston Martin Vision API")

# 1. Boot up the AI Brain
print("Loading trained weights into memory...")
device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

# Load the class names (so we know folder '001' means 'Aston Martin Vantage')
class_names = torch.load('car_classes.pth')

# Rebuild the ResNet50 structure
model = models.resnet50(weights=None)
num_ftrs = model.fc.in_features
model.fc = nn.Linear(num_ftrs, len(class_names))

# Inject your trained weights
model.load_state_dict(torch.load('aston_martin_weights.pth', map_location=device))
model = model.to(device)
model.eval() # Lock the brain into "Prediction Mode"
print("✅ API Brain Ready!")

# 2. Image Processing Pipeline
# 2. Image Processing Pipeline
transform = transforms.Compose([
    transforms.Resize(256),         # Shrink the shortest edge to 256, keeping aspect ratio
    transforms.CenterCrop(224),     # Cut a perfect 224x224 square right out of the middle
    transforms.ToTensor(),
    transforms.Normalize([0.485, 0.456, 0.406], [0.229, 0.224, 0.225])
])

# 3. The API Endpoint (Where the Android app talks to)
@app.post("/predict")
async def predict_car(image: UploadFile = File(...)):
    try:
        # Read the image sent from the phone
        contents = await image.read()
        img = Image.open(io.BytesIO(contents)).convert('RGB')
        
        # Run it through the math transforms
        img_t = transform(img).unsqueeze(0).to(device)
        
        # Ask the RTX 4050 to guess
        with torch.no_grad():
            outputs = model(img_t)
            _, predicted = torch.max(outputs, 1)
            
        # Get the human-readable car name
        car_model_name = class_names[predicted.item()]
        
        return {
            "status": "success",
            "car_model": car_model_name
        }
    except Exception as e:
        return {"status": "error", "message": str(e)}