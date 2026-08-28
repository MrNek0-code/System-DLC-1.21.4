# Нативные хуки: статус целей после ретаргета (1.21.4 → 1.21.11)

Автосверка всех `@Hook(method=...)` с intermediary-таблицей 1.21.11.
Итого: **126 живых**, **12 мёртвых** (8 уникальных методов). Мёртвые пропускаются
в рантайме (`ClassRedefiner.onClass` ловит IllegalArgumentException и ставит остальные).

## Ретаргеты, применённые в коде

- `method_42596` — LightmapHooks: getDarkness(LivingEntity,F,F)F — было getDarknessFactor(F)F (method_42597)
- `method_31595` — ParticleHooks: World.addBlockBreakParticles(BlockPos,BlockState)V — было ParticleManager (method_3046)
- `method_62320` — WorldRenderHooks: WeatherRendering.renderPrecipitation(VCP,Vec3d,WeatherRenderState)V (method_62316)
- `method_22942` — NameTagRenderer: TextRenderer.draw(OrderedText,…)V — старый Text-оверлей возвращал I (method_30882)

## Оставшиеся мёртвые (требуют ручной работы)

### client/render/EntityDispatcherHooks.java
- `method_3954` = **EntityRenderManager.render** — method_72976 render(EntityRenderState,CameraRenderState,DDD,MatrixStack,OrderedRenderCommandQueue)V — тело хука (PlayerChams/NoRender/HitboxChecks) нужно переписывать под render-state модель; сейчас деградирует
  desc 1.21.4: `(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_897;)V`

### client/render/FramebufferBindHook.java
- `method_1235` = **Framebuffer.beginWrite(Z)V** — удалён навсегда (RenderPass-модель); FramebufferBindHook — осознанный passthrough
  desc 1.21.4: `(Z)V`

### client/render/GameMenuHooks.java
- `method_47632` = **GameMenuScreen.disconnect()V** — метод исчез; кандидат для SafeLeave: MinecraftClient.method_18096 disconnect(Screen,Z,Z)V + тело под новые параметры
  desc 1.21.4: `()V`

### client/render/ParticleHooks.java
- `method_3054` = **ParticleManager.addBlockBreakingParticles(BlockPos,Direction)V** — удалён; break-частицы уже покрыты ретаргетом method_31595
  desc 1.21.4: `(Lnet/minecraft/class_2338;Lnet/minecraft/class_2350;)V`

### client/render/WorldRenderHooks.java
- `method_62207` = **WorldRenderer.renderEntities ×4** — прямого successor нет; ближайшие: method_72917 fillEntityRenderStates / method_72916 pushEntityRenders / method_62202 renderMain — переписывать тела
  desc 1.21.4: `(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V`
- `method_3251` = **WorldRenderer.renderLayer ×2** — ближайший successor: method_72157 renderBlockLayers — сигнатура иная, тело переписывать
  desc 1.21.4: `(Lnet/minecraft/class_1921;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V`
- `method_62207` (повторный хук, см. выше)
- `method_62207` (повторный хук, см. выше)
- `method_22977` = **WorldRenderer.renderEntity** — метод исчез; сущности рендерятся через command queue (см. method_72916)
  desc 1.21.4: `(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V`
- `method_1249` = **GlUniform.set(FFF)V** — удалён (shader JSON/GlUniform эпоха); ChunkAnimator требует перевода на GpuBufferSlice-юниформы
  desc 1.21.4: `(FFF)V`
- `method_3251` (повторный хук, см. выше)
- `method_62207` (повторный хук, см. выше)

## День 6 (финал): статус после hookcheck-волны

Живых хуков: 111/142 (DESC-MISMATCH=0). Итоговый список трупов (bind невозможен, ошибки нет):

| Хук | Метод | Фича | Причина/замена |
|---|---|---|---|
| EntityDispatcherHooks:63 | method_3954 (EntityRenderDispatcher.render, 9 парам.) | per-entity редирект (chams-сбор) | рендер сущностей = command queue (72976 state-based); сущности в хуке больше нет |
| FramebufferBindHook:16 | method_1235 (Framebuffer.beginWrite) | редирект привязки FB | beginWrite удалён; семантика = SystemDraw redirect + OutputTarget |
| ParticleHooks:60 | method_3054 (addBlockBreakParticles) | NoRender.check21 | crack-частицы переехали; в y11 ParticleManager нет метода |
| WorldRenderHooks:237 | method_62207 HEAD | инициализация масок ESP | заменён glow-захватом (PlayerOutlineMaskEffect.startCapture) |
| WorldRenderHooks:278 | method_62207 TAIL | восстановление боoleans | заменён endCapture |
| WorldRenderHooks:291 | method_22977 (renderEntity TAIL) | per-entity рендер в маску | заменён glow-захватом |
| WorldRenderHooks:516 | method_1249 (GlUniform.set FFF) | ChunkAnimator сдвиг чанков | GlUniform-сеттеры удалены; нужен GpuBufferSlice-перенос |

MOVED=12 из hookcheck = ложные срабатывания (subset-гэп; runtime сам объявляет override):
ChatScreen×3 (InputHooks) + ×2 (TextFieldHooks), ClientPlayerEntity×5 (TargetAnimation),
ClientPlayNetworkHandler (11120), ReloadableResourceManagerImpl×2 (14486/14488),
TextFieldWidget (48579). Биндинг идёт по runtime-классу — оставлены на родных целях.

UNVERIFIABLE=8: netty (10770/10743), sodium-опциональные (ShaderSourceProvider),
рендер-стейты 4054/3908/4213/4217 (нет в обоих subset'ах).
