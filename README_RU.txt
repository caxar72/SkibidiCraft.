# SkibidiCraft — текстура и парные мечи

## Файлы текстуры
Положи содержимое `src/main/resources` в одноимённую папку своего проекта, сохраняя структуру:
- `assets/skibidicraft/textures/item/laser_sword.png`
- `assets/skibidicraft/models/item/laser_sword.json`
- `assets/skibidicraft/items/laser_sword.json`

## Два меча в руках
Заменить `LaserSwordItem.java` файлом из этого архива.
Рецепт должен выдавать 2 меча. Возьми один в основную руку и нажми ПКМ:
второй меч из инвентаря автоматически переместится в левую руку.
Если левая рука занята, автоматическое экипирование не произойдёт.

После замены файлов запусти GitHub Actions и скачай новый JAR.
