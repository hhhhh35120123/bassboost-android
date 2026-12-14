# เบสหนัก (Android)

แอพเพิ่มเบสและความดังให้ทุกแอพในเครื่อง (เช่น YouTube) ใช้ Equalizer, BassBoost และ LoudnessEnhancer ของ Android กับ audio session 0 (ทั้งระบบ) ผ่าน foreground service และเกาะ session ของแอพเพลงที่ประกาศตัวด้วย

## บิลด์
- Android Studio: เปิดโฟลเดอร์นี้ แล้ว Build > Build APK(s)
- GitHub: push ขึ้น repo แล้ว workflow `Build APK` จะสร้างไฟล์ APK ให้ดาวน์โหลดในแท็บ Actions

## ข้อจำกัด
- การใส่เอฟเฟกต์ทั้งระบบ (session 0) Android ประกาศเลิกสนับสนุนแล้ว แต่ยังใช้ได้กับหลายรุ่น บางรุ่นอาจไม่มีผล
- ถ้าในเครื่องเปิด Dolby Atmos / Samsung Adapt Sound หรือ EQ อื่นอยู่ อาจชนกัน ให้ปิดก่อน
