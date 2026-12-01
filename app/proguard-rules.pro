# R8 / ProGuard rules for Christmas Live Wallpaper

# Keep the WallpaperService entry point referenced by AndroidManifest.xml
-keep public class it.rfmariano.lwp.christmas.engine.ChristmasWallpaperService {
    public <init>();
}
