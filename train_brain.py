import torch

print(f"PyTorch Version: {torch.__version__}")

if torch.cuda.is_available():
    print("✅ SUCCESS: GPU is online!")
    print(f"🧠 AI Engine: {torch.cuda.get_device_name(0)}")
    print(f"💾 VRAM Available: {round(torch.cuda.get_device_properties(0).total_memory / 1e9, 2)} GB")
else:
    print("❌ FAILED: PyTorch is only seeing your CPU.")