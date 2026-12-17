Online AI Apps — Android App Source
==================================

یہ Android WebView ایپ آپ کی موجودہ ویب سائٹ https://www.onlineaiapps.com کو Android app
میں کھولتی ہے۔ ویب سائٹ کا موجودہ backend استعمال ہونے کی وجہ سے PDF/OCR/Image/AI کے
آن لائن ٹولز ویب سائٹ کے مطابق کام کریں گے۔

ضروری شرط: انٹرنیٹ کنکشن اور ویب سائٹ کا آن لائن ہونا۔

APK بنانے کے دو طریقے:
A) اس فولڈر کو GitHub repository میں push کریں۔ GitHub Actions خود APK بنائے گا:
   Actions > Build Android APK > Run workflow
   مکمل ہونے کے بعد Artifacts میں OnlineAIApps-debug-apk ملے گا۔

B) Android Studio میں یہ فولڈر کھول کر Build > Build APK(s) کریں۔

اہم:
یہ native offline implementation نہیں؛ WebView wrapper ہے۔ آپ کی فراہم کردہ Python
Flask backend فائل کا مکمل مقامی Android port ممکن نہیں تھا کیونکہ ساتھ درکار
security/csp.py، tool_guides.py، blog_articles.py، templates اور دیگر assets فراہم نہیں ہوئے۔
