# Porting Notes: SystemDLC Recovered 1.21.4 → 1.21.11

Дата: 2026-08-28. Целевой набор: **Minecraft 1.21.11, Yarn 1.21.11+build.6, Fabric Loader 0.19.3,
Fabric API 0.141.6+1.21.11, Loom 1.17-SNAPSHOT (net.fabricmc.fabric-loom-remap), Gradle 9.5.1, Java 21.**

## 1. Что сделано (полностью)

### Сборка и метаданные
- `gradle.properties`, `build.gradle` (`net.fabricmc.fabric-loom-remap` 1.17-SNAPSHOT), Gradle wrapper 9.5.1.
- `fabric.mod.json`: `version=1.1.0`, `minecraft==1.21.11`, `fabricloader>=0.19.3`.

### Проверенные переименования (дифф маппингов Yarn 1.21.4+build.8 ↔ 1.21.11+build.6, ~6900 изменений)
- `net.minecraft.client.render.VertexFormat` → `com.mojang.blaze3d.vertex.VertexFormat` (вкл. `DrawMode`).
- `com.mojang.blaze3d.platform.GlStateManager` → `com.mojang.blaze3d.opengl.GlStateManager`.
- `EntityRenderDispatcher` → `EntityRenderManager` (+ поле `entityRenderManager`), `BlockEntityRenderDispatcher` → `BlockEntityRenderManager`.
- `BackgroundRenderer` → `net.minecraft.client.render.fog.FogRenderer`.
- Entity: `prevX/Y/Z`→`lastX/Y/Z`, `prevPitch/Yaw`→`lastPitch/Yaw`, `prevHeadYaw/prevBodyYaw`→`lastHeadYaw/lastBodyYaw`, `getPos()`→`.pos`, `getWorld()`→`.world`, `isRemoved()`→`getRemovalReason()!=null`, `canMoveVoluntarily`→`canActVoluntarily`, NBT save/load → `writeCustomData`/`readCustomData`.
- `PlayerInventory.offHand` теперь одиночный `ItemStack` (был `DefaultedList`).
- `Direction/GameMode`: `getId()`→`getIndex()`, `getName()`→`getId()`.
- `RenderTickCounter.getTickDelta(b)`→`getTickProgress(b)`.
- NBT (1.21.5 rework): `getX(k)`→`getX(k,def)`, `getCompound(k)`→`getCompoundOrEmpty(k)`, `getList(k,t)`→`getListOrEmpty(k)`, `contains(k,t)`→`contains(k)`, `StringNbtReader.parse`→`readCompound`.
- `ClickSlotC2SPacket`: геттеры → record-стиль (`syncId()`, `slot()`, `actionType()`).
- `LimbAnimator.getPos/getSpeed` → `getAnimationProgress/getAmplitude`; `resetLastAttackedTicks`→`resetTicksSince`.
- DrawContext: `drawText/drawTextWithShadow` → `void`; `fill(RenderLayer,…)` → `fill(RenderPipelines.GUI,…)` (z-координата убрана); `drawGuiTexture(Function,…)` → `drawGuiTexture(RenderPipelines.GUI_TEXTURED,…)`; `drawItem` без `World`; `drawTooltip` новая сигнатура (+`boolean`); `getMatrices()` → `org.joml.Matrix3x2fStack` (`push→pushMatrix`, `pop→popMatrix`, `translate(x,y,0)→translate(x,y)`, `scale(x,y,1)→scale(x,y)`).
- Массово вырезаны `RenderSystem.*` state-вызовы (blend/depth/cull/lineWidth/setShader/setShaderTexture/…) — состояние теперь в RenderPipeline.
- `BufferRenderer.drawWithGlobalProgram(buf.end())` → `SystemDraw.drawColored(buf, throughWalls)`.
- `VertexRendering.drawBox` (удалён) → `SystemDraw.drawBox` (локальная реализация, 12 рёбер, normal+lineWidth на вершину).

### Новое ядро рендера
- `client/render/SystemDraw.java`: кастомные `RenderPipeline` (LINES/QUADS × ALWAYS/LEQUAL, blend SRC_ALPHA/ONE_MINUS_SRC_ALPHA, depthWrite off, cull off) на сниппете `RenderPipelines.POSITION_COLOR_SNIPPET`; ленивые `RenderLayer.of(name, RenderSetup.builder(pipeline).build())`; `drawColored(BufferBuilder, boolean)`; `drawBox(...)`.
- `DepthState`: LINES-пути переведены на формат `POSITION_COLOR_NORMAL_LINE_WIDTH` (normal+lineWidth как вершинные атрибуты, ThreadLocal толщина).
- `PixelReader`/`SnapshotFramebuffer`/`FramebufferBindHook`: портированы под GpuTexture-модель, pixel read-back деградирует безопасно (см. §3).
- `ShaderLoader`: program-JSON (`shaders/core/*.json`) больше не инжектится (формат удалён в 1.21.5+);
  инжект .fsh/.vsh сохранён. Устаревшие `*.vsh`/`*.json` пост-программ (bloom_*, saturation_pass, motion_blur)
  удалены из ресурсов.

### Нативный мост (graceful fallback — подтверждено)
- Точная автосверка всех хуков с intermediary-таблицей 1.21.11 (инструмент в `tools/porting/`):
  **126 живых / 12 мёртвых** (8 уникальных методов). 4 хука ретаргетнуто прямо в коде
  (LightmapHooks getDarkness, ParticleHooks → World.addBlockBreakParticles, WeatherRendering.renderPrecipitation,
  TextRenderer.draw OrderedText-версия). Оставшиеся 8 — с картой successor-кандидатов в
  `tools/porting/dead_hooks_1.21.11.md` (в основном WorldRenderer-цепочка и EntityRenderManager.render —
  там нужна переписка тел под render-state-модель).
  `ClassRedefiner.onClass` **уже** пропускает несуществующие цели (`IllegalArgumentException` → catch → continue),
  т.е. мод не падает: мёртвые хуки просто не ставятся, функциональность этих хуков деградирует.
- `systemdlc.dll` грузится как раньше (`SystemDlcPreLaunch`), любые сбои — в лог, мод продолжает работу.

## 2. Что осталось (по убыванию важности)

**Эти пункты требуют компиляции для точной доводки — см. §4:**
1. `ShapeShader` (887) / `TextShader` (788) / `SvgShader` (483) / `RoundedTextureShader` / `SkyShader` /
   `TargetESP` / `Trajectories` / `CrosshairTextures` / `OverlayFramebuffers` / `ProjectionUtil` / `ViewModelController` /
   `ColorPicker` — шейдер-кластер (~143 ссылок на ShaderProgramKey/GlUniform, 35 на RenderSystem).
   **Решение по дизайну**: кастомные uniform-блоки core-пайплайнов требуют собственного RenderPass
   (`RenderPass.setUniform(name, GpuBufferSlice)` + `DynamicUniformStorage.write`), но точка доступа к
   GpuDevice/CommandEncoder в Yarn 1.21.11 не замаплена → GUI-эффекты переводятся на геометрию через
   vanilla-пайплайны (`RenderPipelines.GUI`/`GUI_TEXTURED`):
   - градиенты/colorbox/huestrip → per-vertex color (линейная интерполяция — математически 1:1);
   - TextShader (кастомный шрифт-атлас IconAtlas) → текстурные квады GUI_TEXTURED (1:1);
   - ring/progress → тесселяция сегментами (близко 1:1);
   - rounded rect/corners → тесселяция дуг;
   - liquidglass/svg — самые сложные, возможна аппроксимация.
   Геометрия уже частично готова: ShapeShader рисует POSITION_TEXTURE-квадами и зовёт `SystemDraw.drawColored`.
2. `WorldRenderHooks` (15 мёртвых целей), `GameRendererHooks` (4), `LightmapHooks`, `ParticleHooks`,
   `ChamsRenderHooks.method_4054` (EquipmentRenderer), `EntityDispatcherHooks` (2), `NameTagRenderer.method_30882`,
   `NetworkHandlerHooks.method_11120`, `ResourceManagerHooks` (2), `TextFieldAccess/TextFieldHooks/InputHooks` (ChatScreen),
   `TargetAnimation/EntityHooks` (ClientPlayerEntity) — ретаргет на новые intermediary-имена 1.21.11
   (`Hook.method=`), затем возврат функциональности. Готовый список мёртвых целей — в `tools/` (см. §5).
3. `BlurEffect`, `BoxGlowEffect`, `PlayerOutlineEffect`, `PlayerOutlineMaskEffect`, `MipmapCapture`,
   `OverlayFramebuffers`, `MotionBlur`, `Bloom`, `SkyShader`, `CustomFog`-пути: нуждаются в CommandEncoder/
   PostEffectProcessor-переписывании. Yarn 1.21.11 пока НЕ даёт именованных `GpuDevice`/`CommandEncoder`-доступов —
   либо interim intermediary-вызовы, либо ожидание маппингов. Сейчас: безопасная деградация.
4. ~~post_effect JSONs~~ — **ГОТОВО**: bloom/motion_blur/saturation (+ systemdlc-копия) переведены на формат
   1.21.11: `vertex_shader: minecraft:core/screenquad` + `fragment_shader` напрямую, uniforms — типизированные
   объекты-блоки (`{"BlockName": [{"name","type","value"}]}`), GLSL 330 + `layout(std140)` uniform-блоки +
   `SamplerInfo` (OutSize/InSize) вместо одиночных uniform'ов. Вершины больше не подаются атрибутом Position —
   экранный треугольник строится в `core/screenquad.vsh` через gl_VertexID (1.21.9+).
5. Точечные остатки: `IconAtlas`/`ItemIconCache` (AbstractTexture.getGlId/setFilter удалены — GpuTexture),
   `CrosshairTextures`, `HitboxChecks.drawBox`, `CooldownsHud`-хвосты, `SwordItem/PickaxeItem`→Item-предикаты
   (AutoTool/CritChecks), `ModelTransformationMode`→`ItemModelTransformation`(проверить), `PlayerPosition`→`PositionFlag`
   (AutoLeave/NoServerRotate/InventoryActions), `ArmorEntityModel`→equipment-модель (PlayerNameTagHooks),
   `TextRenderer.draw/drawLayer` новые сигнатуры (NameTags, TextVertexConsumer), `ChatHud.getTextStyleAt`,
   `TextFieldWidget.setRenderTextProvider`, `KeyBinding.getCategory`→`KeyBinding.Category`, `Input.movementForward`,
   `EquipmentRenderer.render` сигнатура, `HeldItemRenderer.renderItem` сигнатура, `Screen.tooltip`,
   `EntityModelLayers.PLAYER_*_ARMOR` (удалены), `WorldRenderer.render/frustum` сигнатуры, `Camera.update` сигнатура.

## 3. Сознательные деградации (безопасные no-op до восстановления)
- Чтение пикселей (`PixelReader`) → -1 (иконки предметов из FBO-readback недоступны; GUI работает).
- Блюр/блум/motion-blur/аутлайн-маски → эффекты отключены, мод работает без них.
- GL-шейдерные GUI-эффекты → до переписывания на геометрию — только базовые заливки.

## 4. Сборка/валидация
- В песочнице Arena нет доступа к maven/mojang и нет JDK-компилятора, поэтому финальная доводка «до зелёного
  build» делается локально или через GitHub Actions:
  - локально: `./gradlew build` (wrapper уже 9.5.1);
  - CI: workflow уже написан и лежит в истории репо (`git show d7403ba:.github/workflows/build.yml`),
    но токену бота Arena запрещено пушить файлы в `.github/workflows/` — восстановите одной командой
    `git checkout d7403ba -- .github/workflows/build.yml && git commit -m "ci: add build workflow" && git push`,
    дальше CI гоняется сам на каждый пуш ветки.
- Возможные первые ошибки сборки: константы `DepthTestFunction.ALWAYS/LEQUAL` (enum не смаплен Yarn'ом —
  имена реальные, но проверить), сниппет `RenderPipelines.POSITION_COLOR_SNIPPET` как источник шейдеров,
  статичность `StringNbtReader.readCompound`.

## 4.1 Методологический урок: yarn-repo vs опубликованный yarn
Файлы `.mapping` из репозитория FabricMC/yarn **авторитетны для МЕТОДОВ**, но **НЕ для static FIELD-констант**:
в репо-файле `Items.mapping` 1.21.4 нет ARROW/APPLE/BOW, но опубликованный yarn их содержит (проверено по
javadoc maven.fabricmc.net). Поэтому `DataComponentTypes.POTION_CONTENTS/WEAPON/TOOL`, `Items.*`, enum-константы
(PositionFlag.X, ItemDisplayContext.GUI) и т.п. в коде мода оставлены как есть — их существование подтверждается
только реальной компиляцией. Методные выводы (удаление getLines/getEntityTranslucent/drawBox/…) верны.

## 5. Инструменты портирования (в песочнице, не в репо)
- `/home/user/.cache/porting/`: `mapdiff.py` (дифф маппингов), `cheatsheet.md` (старое→новое по каждому члену),
  `usage.py`+`worklist.json` (затронутые файлы), `inter_1.21.4.tiny`/`inter_1.21.11.tiny` (полные intermediary),
  `lookup.py`+`idx_y11.pkl` (поиск сигнатур), скрипты волн bulk-миграции.

## 6. Справочник открытых API-поверхностей (для продолжения шейдер-кластера)
- **VertexConsumer (y11, полный интерфейс)**: color(I) / color(IIII) / color(FFFF); vertex(FFF),
  vertex(Matrix4fc,FFF), vertex(Matrix3x2fc,FF), vertex(Vector3fc), vertex(MatrixStack$Entry,FFF),
  vertex(MatrixStack$Entry,Vector3ff), vertex(FFFIFFIIFFF); texture(FF); normal(FFF), normal(Entry,FFF/V3f);
  light(I), light(II); overlay(I), overlay(II); lineWidth(F); quad(Entry,Sprite,[F,FFFFF,[I,I]) ×2.
  → мод-implementors (ColoredVertexConsumer, TextVertexConsumer, NoopVertexConsumer, VertexConsumerWrapper,
  Immediate/LayeredBufferSource) надо привести к конформности: `vertex(Matrix4f,…)` → `vertex(Matrix4fc,…)`
  + добавить no-op заглушки новых методов.
- **EntityPosition** (замена PlayerPosition): record(Vec3d comp_3148, Vec3d comp_3149, float yaw, float pitch);
  PlayerPositionLookS2CPacket: `comp_3228()` → EntityPosition, `comp_3229()` → Set<PositionFlag>, ctor(int, EntityPosition, Set).
- **ModelTransformationMode → ItemDisplayContext** (class_811, те же константы GUI/FIRST_PERSON_*).
- **Input**: поля `playerInput` (PlayerInput) и `movementVector` (Vec2f: x=sideways, y=forward).
- **AbstractTexture y11**: getGlTexture()/getGlTextureView()/getSampler() (getGlId/setFilter удалены — методы,
  проверено по репо-дереву; FIELD-констант это не касается).
- **RenderSetup.builder(pipeline).texture(String, Identifier[, Supplier])** — вторая перегрузка для runtime-текстур
  (Supplier — вероятно GpuTexture; проверить компиляцией).
- **RenderPipeline.Builder**: withVertexShader/FragmentShader(Identifier) — можно подключать собственные
  .vsh/.fsh из assets (`systemdlc:core/x` → `assets/systemdlc/shaders/core/x.fsh`); withShaderDefine(String[,F|I])
  — способ запечь MSDF-параметры (AtlasSize/DistanceRange/Weight/Blur) без uniform-блоков.
- **Blend для MSDF-текста**: в 1.21.4 наследовался глобальный GUI-бленд SRC_ALPHA/ONE_MINUS_SRC_ALPHA
  (вывод фрагмента премультиплицирован) — визуал 1:1 требует тот же blend func, не (ONE, 1-SRC_ALPHA).
- **Файлы шейдер-кластера**: TextShader (2 ключа text/text_blur, единая точка draw —
  onFloatIntFloatIconAtlasFloatArrayShaderProgramKey:169), ShapeShader (6 ключей), SvgShader, RoundedTextureShader
  (setShaderTexture ×2), SkyShader, TargetESP (ShaderProgram + POSITION_TEXTURE_COLOR), Trajectories, CrosshairTextures,
  OverlayFramebuffers, ProjectionUtil, ViewModelController, ColorPicker; RenderSystem-остатки: setShader×13,
  setProjectionMatrix×5, getProjectionMatrix×4, getModelViewStack×4, backup/restoreProjectionMatrix×4, setShaderTexture×2.

## 7. RenderSystem-остаток и Tier-1 разблокировки (день 3)

### Сделано (коммит-батч)
- **ShaderCache**: удалён `getShaderProgramKeyByStringVertexFormatDefines` (ShaderProgramKey в y11 отсутствует —
  core-программы теперь RenderPipeline в коде). Гсon-методы `getStringByStringIdentifier`/`getObjectByStringClass` живы.
- **ProjectionUtil**: `setVec3d` больше не читает глобальные матрицы (getters удалены); класс без внешних вызовов —
  оставлен, кэш матриц вырожден.
- **ViewModelController.onMatrix4fFloatFloatBoolean**: проекция×вид пересобираются из состояния игры:
  `Feature.mc.gameRenderer.getProjectionMatrix(1.0F)` (жив в y11, method_74751) × `new Matrix4f().rotation(camera.getRotation())`.
- **ColorPicker**: `RenderSystem.assertOnRenderThread()` вырезан (assert-утилита, вызывающий и так на render-потоке).
- **MotionBlur**: `shaderloader.getOrCreateProgram(ShaderProgramKey)` мёртв → pre-render uniform-аплоады
  (MvInverse/ProjInverse/Prev*/CameraPos/Strength/Samples/Centered/UseDepth) удалены; post-effect рендерится
  с JSON-дефолтами (identity-репроекция ≈ слабый центр. блюр). Захват prev-матриц сохранён.
- **OverlayFramebuffers** (StreamBypass нативный оверлей): beginWrite/endWrite/clear/setTexFilter/setClearColor/
  `Framebuffer.draw(II)`/backup+restoreProjectionMatrix/getModelViewStack/getProjectionType — всё удалено в y11;
  замещены no-op'ами с сохранением потока управления. Нативный путь и так гейтится `Boot.sbCreate` (Win32),
  на не-Windows спит. Полный захват кадра требует encoder (Tier-1).

### Tier-1 разблокировки (найдено в y11-маппингах, ещё не использовано)
- **`DynamicUniformStorage(String name, int blockSize, int capacity)`** — публичный ctor; 
  `write(DynamicUniformStorage.Uploadable)` → **GpuBufferSlice**; `Uploadable = void write(ByteBuffer)` (лямбда!).
  ⇒ произвольные uniform-блоки std140 БЕЗ GpuDevice.
- **`ProjectionMatrix2(String, nearZ, farZ, invertY).set(w,h)` → GpuBufferSlice** — официальный генератор ortho-слайса
  (GUI-стиль); `RenderSystem.setProjectionMatrix(GpuBufferSlice, ProjectionType)` жив ⇒ свап проекции возможен!
- **`VertexFormat.Builder.add(String, VertexFormatElement)`** жив ⇒ кастомные vertex-форматы
  (атрибут-бейкинг uniform'ов: SkyShader/Trajectories_params как vertex-атрибуты, 4 вершины × N float).
- **`PostEffectPass.render(state, Map targets, GpuBufferSlice)`** (method_62255) — динамические uniform'ы
  post-эффектов через слайс; доступ к passes PostEffectProcessor'а — через accessor-mixin (полей в subset нет).
- **`CommandEncoder.createRenderPass(Supplier<pipeline>, GpuTextureView, OptionalInt)`** (mapped!) — но инстанс
  энкодера не выдаётся (GlBackend.commandEncoder — приватное поле, getter нет) ⇒ accessor-mixin на GlBackend.
  Это откроет полный custom-RenderPass с `RenderPass.setUniform(String, GpuBufferSlice)` = 1:1 кастомные uniform'ы.
- RenderPass.setUniform/setVertexBuffer(s)/setIndexBuffer/bindTexture/draw(Indexed)/enableScissor — mapped.

### Остаток шейдер-кластера
- SkyShader: NDC-квад + 15 uniform'ов (камера-базис 3×vec3, цвета, fov, speed/size/…) → атрибут-бейкинг или Tier-1.
- Trajectories: FillColor/EdgeColor/ViewDir/IsDome/GlobalAlpha + dome-геометрия → тот же паттерн.
- ~30 program-format vsh/fsh в assets/minecraft/shaders/core — большинству соответствуют уже переписанные
  geometry-пути (rect/gradient/colorbox/huestrip/ring/svg/texture); остаток — sky/trajectories/motion_blur-смежные.

## 8. Статус к концу дня 3 (после SkyShader)

Шейдер-кластер закрыт по 1:1/деградации: Shape/Svg/RoundedTexture/Text(MSDF)/Trajectories/Sky.
SkyShader: 5 программ (nebula/aurora/stars/plasma/neon) → GLSL330 в systemdlc/shaders/core,
uniform'ы как вершинные атрибуты P0..P6 (VertexFormatElement.register id 10-16 GENERIC,
BufferBuilder.beginElement→MemoryUtil; константа на кваде ⇒ интерполяция точная), vsh без матриц
(NDC) ⇒ свап проекции не нужен. Осторожно: register(id,count|bytes,Type,Usage,index) — семантика
2-го аргумента и наличие Usage.GENERIC не проверены компиляцией (флаг для offline ECJ).

### Оставшийся хвост (следующая сессия)
1. **7 Java-файлов кластера** (grep ShaderProgramKey|GlUniform|ShaderUniforms.|setShader):
   AttackEffects, JumpCircles, TargetESP, BlurEffect, BoxGlowEffect, PlayerOutlineEffect,
   PlayerOutlineMaskEffect — спрайты эффектов/блюр/аутлайн; паттерн тот же: атрибут-бейкинг
   (как Sky) или geometry (как Trajectories), blur/outline — post_effect JSON.
   Ассеты-кандидаты в assets/minecraft/shaders/core: attack_*, jump_*, box_glow_*, blur*,
   player_outline_*, targetesp_glow, plasma_pinch, bloom_* (1.21.4-формат, ждут миграции/удаления).
2. ShaderUniforms.java компилируется (ShaderProgram.getUniform жив, method_34582) — мёртвые
   хелперы оставить.
3. OverlayFramebuffers/MotionBlur Tier-1: DynamicUniformStorage.Uploadable + accessor-mixin на
   GlBackend.commandEncoder / PostEffectProcessor passes.
4. CI: `git checkout d7403ba -- .github/workflows/build.yml`.
5. Offline ECJ compile (tools/porting/genstubs.py) — полная проверка сигнатур
   (в т.ч. VertexFormatElement.register, Usage.GENERIC, RenderSetup.texture Supplier).

## 9. День 4: спрайт-семейство закрыто; открыт OutputTarget (рендер-в-текстуру)

### Сделано (0c9b65f)
- AttackEffects (plasma_pinch/attack_sparks/attack_shock/attack_slash), JumpCircles (jump_circle/jump_wave
  c SceneSampler-супплаем snapshot-FB), TargetESP (targetesp_glow) — атрибут-бейкинг P0..P5,
  SystemShader.spriteLayer/spriteFormat/writeParams/toClip; общий sprite.vsh (GLSL330, без матриц);
  fsh-миграции с #define uniform→varying. У TargetESP пойман последний BufferRenderer.drawWithGlobalProgram.
- CI build.yml восстановлен ЛОКАЛЬНО, но push заблокирован: GitHub App токен без `workflows` permission —
  файл оставлен untracked (.github/workflows/build.yml на диске), добавить вручную из d7403ba.

### Ключ: OutputTarget (рваный ⇒ весь FB-пост-фамилий переносим)
- `RenderSetup.Builder.outputTarget(OutputTarget)` (method_75931); **`new OutputTarget(String name,
  Supplier<Framebuffer>)`** публичен, `getFramebuffer()→Framebuffer(class_276)`; SimpleFramebuffer
  расширяет Framebuffer ⇒ рендер в SimpleFramebuffer через RenderLayer = РАБОТАЕТ.
- Копия main→fb: fullscreen-квVP pipeline с outputTarget(fb) + texture("InSampler", supplier=main.colorAttachment).
- CAUTION: RenderPipeline кэшируется по ИНСТАНСУ в GlBackend.pipelineCompileCache ⇒ статический кэш
  RenderPipeline per name; RenderLayer.of можно аллоцировать на каждый проход (дёшево), но НЕ строить
  новый RenderPipeline на кадр.

### План BlurEffect (аналогично BoxGlow/PlayerOutline×2)
- update() quad: NDC (-1..1) + texture(0..1) + writeParams (sprite.vsh уже даёт vUv=UV0).
- blur: 2 параметра — P0=(dirX,dirY,radius,0), P1=(inW,inH,0,0); InSampler=supplier fb.
  Проходы: main→fb1 (copy, Radius=0), fb1→fb2 (H), fb2→fb3 (V), composite→main
  (BlurSampler=fb3, MainSampler=fb1).
- blur_composite: 3 параметра — P0=(mix,dim,overlayPass,0), P1=BoxRect, P2=BoxRadius.
- Заменяемое API: beginWrite→outputTarget; framebuffer.draw(II)→copy-pass; addSamplerTexture→
  RenderSetup.texture(supplier); OverlayFramebuffers.getFramebuffer2/3 связаны (StreamBypass).
- PixelReader.onSimpleFramebuffer — уже деградирован (GpuDevice недоступен), не трогать.
- Ещё не читаны: box_glow_*.fsh, player_outline_*.fsh uniforms — тот же паттерн (ping-pong + композит).

## 10. День 4, финал: BlurEffect + BoxGlowEffect перенесены; PlayerOutline = отдельный пакет

### Сделано (90ed7fd, 02f88ce)
- **BlurEffect**: полный FB-конвейер (main→fb1 copy → H-блюр → V-блюр → композит в main) на
  fbPass/fullscreenQuad; BoxRect/BoxRadius арифметика 1:1 (getBoxParams), Radius=0 = copy-ветка fsh.
- **BoxGlowEffect**: SystemDraw получил глобальный **redirect через OutputTarget** (setRedirectTarget,
  IdentityHashMap-кэш слоёв) — семантика beginWrite для наших drawColored-геометрий; очистка глоу-FB —
  zero-write проходом fb_clear.fsh (encoder-less замена setClearColor+clear); пинг-понг box_glow_blur +
  box_glow_blit. BoxEspRenderer не тронут (редирект глобальный).
- box_glow_blur/blit + fb_clear + blur/blur_composite мигрированы в systemdlc (GLSL330, P-атрибуты).

### PlayerOutline×2 — что выяснено (НЕ перенесено, отдельный пакет)
- **Post-цепочка** (PlayerOutlineMaskEffect.onMinecraftClient…): mask→blur H (fb3)→V (fb4)→blit в main;
  blur: MaskSampler+MaskSize/Direction/Radius (2 P-атрибута, как box_glow_blur);
  blit: BlurSampler+MaskSampler + 17 float uniform'ов: OutlineColor(4), OutlineColorTop(4), FillColor(4),
  Intensity, FillAlpha, Time, FlameStrength, GradientSpeed → P0..P4 (5 атрибутов, влезает в sprite.vsh).
  Механически переносится fbPass'ом за один заход.
- **Захват маски сломан фундаментально**: метод 1.21.4 `WorldRenderer.renderEntity` (method_22977) в y11
  УДАЛЁН (сущности — через command queue, method_72916; см. dead_hooks_1.21.11.md §39). Схема оригинала:
  REPLACE WorldRenderer.getFramebuffer (method_22990) на FramebufferSwap-FB + per-entity тумблер
  (framebuffer2/3 = mask/маска2) + Unsafe-переключения двух boolean-полей EntityRenderManager
  (ReflectionCache-оффсеты: boolean#0/#1 — в y11 семантика полей ДРУГАЯ, включать нельзя!).
- Варианты y11-захвата (на выбор в след. сессии):
  (a) ванильный outline-путь (team color / OutlineVertexConsumerProvider-наследник в render-state эру);
  (b) повторный рендер модели игрока flat-цветом в mask-FB из EntityRenderState (свои матрицы);
  (c) mixin в command-queue submit (method_72916) с подменой output target у конкретных сущностей.
- copyDepthFrom(Framebuffer) ЖИВ в y11 ✓ (маска с depth-тестом возможна).
- GameRendererHooks: PlayerOutlineEffect.onMinecraftClientFloat/onHandGlowMinecraftClient/isFramebuffer —
  вызвать после решения о захвате; сейчас компилируются, но цепочка не активируется (маска не пишется).

### Хвост (обновлённый)
1. PlayerOutline capture+post (этот пакет) — 2 Java-файла + 2 fsh + WorldRenderHooks/FramebufferSwap/
   GameRendererHooks согласование.
2. Offline ECJ compile (genstubs.py) — теперь ЕЩЁ ВАЖНЕЕ: проверить VertexFormatElement.register
   (2-й аргумент), Usage.GENERIC, RenderSetup.texture(Supplier), OutputTarget ctor, draw(II)-замены.
3. CI build.yml: лежит untracked (App-токен без workflows permission) — добавить вручную из d7403ba.
4. Tier-1 (DynamicUniformStorage/GlBackend accessor) —MotionBlur/OverlayFramebuffers полноценность.

## 11. День 5: закрытие API-валидации (apicheck = 0 реальных нарушений)

Инструмент `tools/porting/apicheck.py` (yarn11 + кросс-дифф с yarn4) финальный прогон:
**191 «нарушение» = 100% шум** (INHERITED? — в yarn нет иерархии; UNKNOWN — enum-константы вне
маппингов в обеих версиях; IMPORT — классы, доказуемые дескрипторами: `platform/SourceFactor`,
`platform/DestFactor`, `platform/DepthTestFunction`, authlib `GameProfile`). REMOVED/ARITY = 0.

Закрыто в этой волне:
- `DrawContext.draw()` → `drawDeferredElements()` (5 файлов); `requestRespawn` → каст
  `instanceof ClientPlayerEntity` (метод переехал в y11); `ObjectAllocator` → `net.minecraft.client.util.memory` (4 файла).
- Мёртвые импорты `GlStateManager.SrcFactor/DstFactor` удалены (10 файлов, использований 0).
- **MatrixUtil переписан на `org.joml.Matrix3x2fStack`** (+ `toMatrix4f(Matrix3x2fc)` для
  шейдер-матриц); retyped локальные в HudPanel/WaypointsHud; все 8 вызывателей (ContextMenu,
  HudEditorOverlay, NotificationToast, ProfileBar, RenderElement×2, NotificationManager) уже
  передают 3x2 — фикс закрыл их всех.
- `ShaderUniforms` редуцирован до ARGB-хелперов (GlUniform в y11 — пустой класс, все сеттеры
  удалены; выживший потребитель — ShapeShader.getFloatByInt3).
- `HeldItemHooks`/`FakePlayerCopy`: вызовы `HeldItemRenderer.renderItem` (7 арг) и
  `EntityRenderManager.render` (8 арг) закомментированы с TODO — в y11 рендер сущностей/руки
  идёт через `OrderedRenderCommandQueue` (class_11659), очередь не построить вне ванильного
  пути. Деградация: второй проход маски ViewModel и призрак фейк-игрока не рисуются
  (ClassRedefiner всё равно не сматчит новые сигнатуры тел — ваниль остаётся).
- `MipmapCapture`: beginWrite/Framebuffer.draw → фулскрин-проход `fb_copy.fsh` (новый шейдер)
  в OutputTarget; GL-id текстуры через `((GlTexture)getColorAttachment()).getGlId()`;
  мип-генерация осталась на сыром GL (GlStateManager._bindTexture/_texParameter живы).
- **§10-решение: PlayerOutlineEffect + PlayerOutlineMaskEffect = graceful-стабы** (все public
  сигнатуры сохранены, тела no-op; isFramebuffer→false, get*Framebuffer→null). Причина:
  вся цепочка (ShaderProgramKey/GlUniform.set/addSamplerTexture/beginWrite/setClearColor)
  удалена в y11; полный перенос = fbPass("player_outline_blur"|"player_outline_blit") +
  цвета как P0/P1-параметры + fb_clear-проход — рецепт зафиксирован в javadoc обоих классов.
  Деградация: PlayerESP-аутлайн и HandGlow-маска не визуализируются; ViewModelController
  пик-селект маски → -1 (Framebuffer.fbo удалён).
- apicheck.py закоммичен в `tools/porting/` (yarn-архивы остаются вне git — /home/user/tools).

Восстановление истории: песочница пересоздана с чистого клона (origin содержал только базовый
коммит fca089d с zip); всё дерево порта восстановлено из workspace-снапшота и закоммичено
одним чекпоинтом (963 файла). Push не выполнен: GitHub-аутентификация сессии потеряна (401) —
требуется переподключение GitHub в Arena, затем `git push -u origin arena/01a047dc-system-dlc-1-21-4`.

## 12. День 6: массовый ретаргет хуков + PlayerOutline реализован (glow-захват)

### hookcheck.py + семантика биндинга
`tools/porting/hookcheck.py` — валидатор @Hook по intermediary-ID (свой загрузчик: id-индекс,
$-иннер-классы, кросс-дифф y4). Семантика фреймворка доказана по ClassRedefiner:
биндинг = `getDeclaredMethods(целевой класс)` имя+desc; несовпало → IllegalArgumentException →
**молчаливый пропуск хука** (фича тихо умирает, краша нет).

**Итог прогона: LIVE=111/142, DESC-MISMATCH=0.** MOVED=12 = ложные (subset-гэп: ChatScreen/
ClientPlayerEntity/ClientPlayNetworkHandler/ReloadableResourceManagerImpl/TextFieldWidget
в рантайме САМИ объявляют override — биндинг по runtime-классу, а не по subset-файлу;
исторически подтверждено по yarn-javadoc ChatScreen.mouseClicked/render). REMOVED=7 — реальные
трупы (см. dead_hooks_1.21.11.md): 3954, 1235, 3054, 62207×2, 22977, 1249.

### Ключевые ретаргеты (revived фичи)
- **WorldRenderer.render 22710** (7→10 парам.) — оживил весь TAIL-пайплайн: MotionBlur/Bloom/
  Saturation/ESP-пост/MipmapCapture/ThemeModule/ModuleDispatcher.render3; два старых 62214-хука
  → 22710 HEAD/TAIL (RotationBuffer, dispatcher render/render4/render5, OverlayFramebuffers);
  MatrixStack пересобирается `new MatrixStack(); multiply(camera.getRotation())`.
- Entity-пасс: 62207-dispatcher-хуки → **72916 pushEntityRenders** HEAD/TAIL (render2/render6).
- renderLayer 3251×2 → **72157 renderBlockLayers(Matrix4fc;DDD)** — ChunkAnimator жив.
- Sky 62302/62305/62306/62307, облака 62204, world border 62322 — новые desc.
- **FogRenderer.applyFog 3211** — Fog→Vector4f (NoFog = 1e9-дистанции, CustomFog клампит x/y;
  layout векторной формы не документирован Mojang — помечено experimental).
- GameRenderer 3172×2, InGameOverlay 23070, HeldItemRenderer 3228 (VCP→queue; вторые
  mask-проходы выпилены с рецептом в комментарии), EquipmentRenderer 64078, armor 65614,
  NameTagVisibility 3926, ChatHud 1805 (ChatHud.Backend), NameTagRenderer 22942/27521 (void).
- Чат-инпут: 25402→(MouseInput;Z)Z, 25404→(KeyInput)Z, 1457→(J;CharInput)V (asString, модификаторы
  теряются); SafeLeave 47632→MinecraftClient.disconnect 18096(Screen;ZZ).
- Тряпка-возвраты после ложных MOVED: TargetAnimation×5/NetworkHandler 11120/ResourceManager
  14486+14488/TextFieldAccess 48579 — оставлены на родных runtime-override целях.

### PlayerOutlineMaskEffect — ПОЛНАЯ реализация (§10 закрыт)
Захват маски больше не свой FB-редирект, а **ванильная glow-система** (жива в y11):
- 22710 HEAD: `startCapture` — целевые игроки (предикат 1:1: !=self, alive, !removed, !spectator,
  first-person skip, friend→check5, isPlayerEntity4) получают `setGlowing(true)`; ваниль сама
  пишет их в `WorldRenderer.entityOutlineFramebuffer` (field_53080, рефлексия по
  intermediary+named). 22710 TAIL: `endCapture` — восстановление флагов.
- `canDrawEntityOutlines` 3270 REPLACE → true при захвате (маршрутизация не зависит от
  видео-опции); `drawEntityOutlinesFramebuffer` 3254 CANCELLABLE → false при захвате
  (ванильный сплошной блит подавлен).
- Пост-цепочка (в 22710 TAIL, как в 1.21.4): mask → blur H (полразрешения, OutputTarget A) →
  blur V (B) → blit в main; `player_outline_blur.fsh` (2 параметра) и `player_outline_blit.fsh`
  (5 параметров = 17 бывших uniform'ов: OutlineColor/Top/Fill/(Intensity,FillAlpha,Time,Flame)/
  GradientSpeed) мигрированы на GLSL330 sprite-конвенцию.
- Деградация: одна маска на кадр — друзья светятся основным цветом (отдельный «цвет друзей»
  требует второго захвата); глубина маски = ванильная (без copyDepthFrom — glow сквозь стены).
PlayerOutlineEffect (HandGlow) остаётся стабом — маска руки требует OrderedRenderCommandQueue.
