import torch
import torch.nn as nn
import torch.optim as optim
from torchvision import models, transforms, datasets
from torch.utils.data import DataLoader
import os

def main():
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"\n--- 🧠 INITIATING FULL TRAINING ON: {device.type.upper()} ---")

    data_dir = './car_data/car_data' 
    
    data_transforms = {
        'train': transforms.Compose([
            transforms.Resize((224, 224)),
            transforms.RandomHorizontalFlip(),
            transforms.ToTensor(),
            transforms.Normalize([0.485, 0.456, 0.406], [0.229, 0.224, 0.225])
        ])
    }

    train_dataset = datasets.ImageFolder(os.path.join(data_dir, 'train'), data_transforms['train'])
    train_loader = DataLoader(train_dataset, batch_size=32, shuffle=True, num_workers=0)
    class_names = train_dataset.classes

    print("1. Modifying ResNet50 for 196 Cars...")
    model = models.resnet50(weights=models.ResNet50_Weights.DEFAULT)
    
    for param in model.parameters():
        param.requires_grad = False
        
    num_ftrs = model.fc.in_features
    model.fc = nn.Linear(num_ftrs, len(class_names)) 
    model = model.to(device)

    criterion = nn.CrossEntropyLoss()
    optimizer = optim.Adam(model.fc.parameters(), lr=0.001)

    # 🚀 THE EPOCH LOOP
    epochs = 5
    print(f"\n2. Starting Training for {epochs} Epochs...")
    
    for epoch in range(epochs):
        print(f"\n--- Epoch {epoch + 1}/{epochs} ---")
        model.train()
        running_loss = 0.0
        
        for batch_index, (inputs, labels) in enumerate(train_loader):
            inputs, labels = inputs.to(device), labels.to(device)

            optimizer.zero_grad()
            outputs = model(inputs)
            
            loss = criterion(outputs, labels)
            loss.backward()
            optimizer.step()
            
            running_loss += loss.item()

            if batch_index % 50 == 0 and batch_index > 0:
                print(f"Batch {batch_index}/{len(train_loader)} - Current Loss: {loss.item():.4f}")
                
        epoch_loss = running_loss / len(train_loader)
        print(f"✅ Epoch {epoch + 1} Average Loss: {epoch_loss:.4f}")

    # 💾 SAVING THE BRAIN
    print("\n3. Training Complete! Exporting the AI Brain...")
    torch.save(model.state_dict(), 'aston_martin_weights.pth')
    
    # We also need to save the class names so the server knows which folder matches which car
    torch.save(class_names, 'car_classes.pth')
    print("✅ SUCCESS: 'aston_martin_weights.pth' and 'car_classes.pth' saved to your project folder!")

if __name__ == '__main__':
    main()