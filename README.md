# Panorama Manager

### Mod Features
Hide the main menu, capture, and switch title screen panoramas. Supports resource packs and mods with panoramas.

**How to use the mod**

To show panorama just press ***F1 (default key)***. To return press it again.
In the world, press ***F7 (default key)*** to create a new panorama. 

In the Main Menu you can see a new button: *"Panorama Manager"*
![Main Menu with the mod|503](https://cdn.modrinth.com/data/cached_images/353d83148c8246ff5f926d9e1830f388b9aef1d4_0.webp)

Here you can see and choose one of the available panoramas. Mod try found panoramas in the other mods, in the resource packs, and created by you using this mod.

![Panorama Manager Menu|524](https://cdn.modrinth.com/data/zQwou5ho/images/c0b82387089d867934f505489ce3aec29f7327ce.png)

![Preview icon|33](https://cdn.modrinth.com/data/cached_images/b50c4a10878c7616f93ae8133ec79f5820d7df44.png) - Preview Mode (F1)

![Folder Button](https://cdn.modrinth.com/data/cached_images/449497b89fe54570b00a564378d20defdedfc063.png)- Open the panoramas folder. Here you can find every panorama created by using this mod

Default - return back panorama, like a first launch

Category - For easily searching for the panorama that you want to use. 4 Categories available: Vanilla, Built-in, Mods, Resource Packs

List - Show all panoramas in the selected category like a world select
![List of Panoramas|610](https://cdn.modrinth.com/data/zQwou5ho/images/eb08aac074fc9c6c3a5c7ddf751c34ffcf4c4686.png)

**Note**
- Panoramas that a mod downloads or generates while the game is running are not listed

**For mod developers**

Want your panoramas to appear in Panorama Manager? Put six images in any folder inside your mod's `assets`:

```
assets/<your_mod_id>/textures/gui/panorama/my_panorama/
├── panorama_0.png  (front)
├── panorama_1.png  (right)
├── panorama_2.png  (back)
├── panorama_3.png  (left)
├── panorama_4.png  (up)
└── panorama_5.png  (down)
```

- The path is up to you, only the file names matter
- All six files are required and must be the same size
- The folder name is shown as the panorama name, so choose a clear one
- You can add as many panoramas as you want, each in its own folder
- They appear in the **Mods** category
