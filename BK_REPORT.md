# Raport: moduły BK Client a Vantix

Lista pochodzi z **zdekompilowanego `ModuleManager`** (analiza statyczna, plik nie był uruchamiany): BK rejestruje **163 modułów**.

## Podsumowanie

| Status | Liczba |
|---|---|
| Odpowiednik we własnym kodzie Vantix (nazwa taka sama lub bliska) | 26 |
| Częściowy odpowiednik | 3 |
| Brak w Vantix | 134 |

## Ważne zastrzeżenie

**Żaden moduł nie został przeniesiony na poziomie kodu.** Klasy BK są skompilowane na nazwach pośrednich Fabrica (`class_xxxx`, `method_xxxx`), a Vantix używa nazw Mojanga. Bez plików mapowań (niedostępnych w środowisku, w którym pracuję) nie da się ich automatycznie przetłumaczyć, a przepisanie ~160 modułów ręcznie przekracza jedną sesję. Moduły oznaczone jako "odpowiednik" są napisane od zera przez mnie, ich ustawienia **nie** są 1:1 z oryginałem (wyjątek: AutoTrap, którego nazwy i wartości domyślne ustawień odczytałem z oryginału).
Kolumna "Działa" jest pusta celowo: nic nie zostało przetestowane w grze.

## Pełna lista

| Kategoria BK | Moduł BK | Status w Vantix |
|---|---|---|
| basefinder | AmethystBypass | BRAK |
| basefinder | AntiVanish | BRAK |
| basefinder | BaseFinder | Częściowy odpowiednik: BlockFinder |
| basefinder | BlockEntityESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| basefinder | ChunkScanner | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| basefinder | HoleESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| basefinder | HomeMeta | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| basefinder | LightDebug | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| basefinder | NetheriteFinder | Częściowy odpowiednik: BlockFinder (opcja Ancient Debris) |
| basefinder | PlacedBlockFinder | BRAK |
| basefinder | PlayerBypass | BRAK |
| basefinder | PlayerBypass2 | BRAK |
| basefinder | PrimeChunkFinder | BRAK |
| basefinder | Quantum | BRAK |
| basefinder | RenderDistanceToggle | BRAK |
| basefinder | SpawnerFinder | Odpowiednik (własny kod): SpawnerFinder |
| basefinder | SusChunkFinder | BRAK |
| bkmods | AutoMarket | BRAK |
| bkmods | AutoPotions | BRAK |
| bkmods | AutoZmianka | BRAK |
| combat | AimAssist | Odpowiednik (własny kod): AimAssist |
| combat | AnchorExploder | BRAK |
| combat | AnchorTap | BRAK |
| combat | Aura | Odpowiednik (własny kod): KillAura |
| combat | AutoArmor | Odpowiednik (własny kod): AutoArmor |
| combat | AutoCrystal | Częściowy odpowiednik: CrystalBreaker (tylko niszczenie, bez stawiania) |
| combat | AutoDripstone | BRAK |
| combat | AutoGapple | Odpowiednik (własny kod): AutoGapple |
| combat | AutoPotion | BRAK |
| combat | AutoTotem | Odpowiednik (własny kod): AutoTotem |
| combat | AutoTrap | Odpowiednik (własny kod): AutoTrap |
| combat | AutoWeb | Odpowiednik (własny kod): AutoWeb |
| combat | BackTrack | BRAK |
| combat | CrystalOptimizer | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| combat | ElytraTarget | BRAK |
| combat | ErrorKiller | BRAK |
| combat | Hitboxes | BRAK |
| combat | KnockbackDisplacement | BRAK |
| combat | NoMissDelay | BRAK |
| combat | TargetStrafe | BRAK |
| combat | TriggerBot | Odpowiednik (własny kod): TriggerBot |
| combat | Velocity | BRAK |
| combat | WTap | BRAK |
| movement | AirStuck | BRAK |
| movement | AutoSprint | Odpowiednik (własny kod): AutoSprint |
| movement | Flight | Odpowiednik (własny kod): Flight |
| movement | HighJump | Odpowiednik (własny kod): HighJump |
| movement | NoSlow | BRAK |
| movement | NoWeb | BRAK |
| movement | Speed | Odpowiednik (własny kod): Speed |
| movement | Spider | Odpowiednik (własny kod): Spider |
| movement | Strafe | Odpowiednik (własny kod): Strafe |
| movement | Timer | BRAK |
| movement | WaterSpeed | Odpowiednik (własny kod): WaterSpeed |
| movement | WindHop | BRAK |
| other | AnticheatDetect | BRAK |
| other | Assist | BRAK |
| other | AutoAccept | BRAK |
| other | AutoAuth | Odpowiednik (własny kod): AutoLogin |
| other | AutoSign | BRAK |
| other | AutoTool | Odpowiednik (własny kod): AutoTool |
| other | ChatSpammer | BRAK |
| other | DeathCords | Odpowiednik (własny kod): DeathPoint |
| other | EffectRemover | BRAK |
| other | FakePlayer | BRAK |
| other | FastItemUse | BRAK |
| other | FastPlace | BRAK |
| other | HitSound | BRAK |
| other | InventoryCleaner | BRAK |
| other | NameProtect | BRAK |
| other | OpSec | BRAK |
| other | Panic | Odpowiednik (własny kod): Panic |
| other | PerformanceProfiler | BRAK |
| other | RussianRoulette | BRAK |
| other | Sounds | BRAK |
| other | StreamerMode | BRAK |
| other | TestModule | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| other | TinyTask | BRAK |
| other | UseTracker | BRAK |
| other | WebRadar | BRAK |
| other | WindowScreen | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| player | AutoEat | Odpowiednik (własny kod): AutoEat |
| player | AutoLeave | BRAK |
| player | AutoSwap | BRAK |
| player | Blink | BRAK |
| player | ElytraUtils | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| player | FreeCam | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| player | GuiMove | BRAK |
| player | InvUtils | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| player | InventorySet | BRAK |
| player | MiddleClick | BRAK |
| player | MineHelper | BRAK |
| player | NoDelay | BRAK |
| player | NoFall | Odpowiednik (własny kod): NoFall |
| player | NoInteract | BRAK |
| player | NoJumpDelay | BRAK |
| player | NoPush | BRAK |
| player | Nuker | Odpowiednik (własny kod): Nuker |
| player | PlayerUtils | BRAK - klasa pomocnicza zarejestrowana jako moduł |
| player | Scaffold | Odpowiednik (własny kod): Scaffold |
| player | Stealer | Odpowiednik (własny kod): ChestStealer |
| player | TargetPearl | BRAK |
| visuals | Ambience | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | AntiAim | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | AntiInvisible | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ArmorGlass | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | AspectRatio | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Beautifully | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Blizzard | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | BlockESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | BlockOutline | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Capes | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ChinaHat | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ChunkAnimator | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Cosmetics | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Crosshair | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | CustomChatModule | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | CustomFog | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | CustomHotbar | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | CustomSwords | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Emotes | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | FreeLook | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | FriendMarkers | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | GlassVapor | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | GroundParticles | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | HandsShader | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | HpCounter | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Interface | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ItemInspect | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ItemPhysics | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | JumpCircles | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | KillEffects | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | LarpAna | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | LogoutSpot | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Lyrics3D | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | MenuModule | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | MotionBlur | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Particles | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Pet | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | PickBlowup | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | PlayerVisibility | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | PopChams | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Prediction | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Removals | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ScoreboardTweaks | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ShaderESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ShowLore | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | SkinChanger | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Sky | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | SmoothCamera | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | StorageESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | SwingAnimation | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | TNTTimer | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | TargetESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Tracers | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Trails | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | TrapESP | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | ViewModel | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Waypoints | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | World | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | XRay | BRAK - wymaga renderowania 2D/3D w świecie lub HUD (nieobsłużone w 1.21.11) |
| visuals | Zoom | Odpowiednik (własny kod): Zoom |
