# Migration cheatsheet 1.21.4 -> 1.21.11


## RenderSystem
- method `blendFunc` (com.mojang.blaze3d.platform.GlStateManager$SrcFactor, com.mojang.blaze3d.platform.GlStateManager$DstFactor) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/SwapWheelEditor.java, client/module/player/SwapWheel.java, client/module/visual/AttackEffects.java, client/module/visual/TargetESP.java, client/render/BoxGlowEffect.java, client/render/OverlayFramebuffers.java
- method `blendFuncSeparate` (com.mojang.blaze3d.platform.GlStateManager$SrcFactor, com.mojang.blaze3d.platform.GlStateManager$DstFactor, com.mojang.blaze3d.platform.GlStateManager$SrcFactor, com.mojang.blaze3d.platform.GlStateManager$DstFactor) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/JumpCircles.java, client/render/BlurEffect.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java, client/render/TextShader.java
- method `clear` (I) -> V  =>  УДАЛЁН из RenderSystem; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementManager : () -> V
    - net.minecraft.client.font.FontManager$Fonts : () -> V
    - net.minecraft.client.font.FontStorage : () -> V
    - net.minecraft.client.font.GlyphBaker : () -> V
    - net.minecraft.client.font.GlyphContainer : () -> V
    - net.minecraft.client.gl.DynamicUniformStorage : () -> V
    - net.minecraft.client.gl.DynamicUniforms : () -> V
    - net.minecraft.client.gui.hud.BossBarHud : () -> V
    - net.minecraft.client.gui.hud.ChatHud : (Z) -> V
  использование: client/gui/widget/ColorPicker.java, client/module/render/ItemESP.java, client/module/render/Tracers.java, client/module/render/Trajectories.java, client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java ...
- method `colorMask` (Z, Z, Z, Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/BlurEffect.java, client/render/OverlayFramebuffers.java
- method `depthMask` (Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/render/ItemESP.java, client/module/render/Trajectories.java, client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/module/visual/TargetESP.java ...
- method `enableScissor` (I, I, I, I) -> V  =>  УДАЛЁН из RenderSystem; одноимённые существуют в:
    - com.mojang.blaze3d.systems.RenderPass : (I, I, I, I) -> V
    - net.minecraft.client.gui.DrawContext : (I, I, I, I) -> V
    - net.minecraft.client.gui.render.GuiRenderer : (net.minecraft.client.gui.ScreenRect, com.mojang.blaze3d.systems.RenderPass) -> V
    - net.minecraft.client.gui.widget.EntryListWidget : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/gui/widget/ScissorStack.java
- method `getString` (I, java.util.function.Consumer) -> V  =>  УДАЛЁН из RenderSystem; одноимённые существуют в:
    - net.minecraft.client.realms.util.JsonUtils : (java.lang.String, com.google.gson.JsonObject) -> java.lang.String
    - net.minecraft.command.argument.NbtPathArgumentType$NbtPath : () -> java.lang.String
    - net.minecraft.component.type.CustomModelDataComponent : (I) -> java.lang.String
    - net.minecraft.nbt.NbtCompound : (java.lang.String) -> java.util.Optional
    - net.minecraft.nbt.NbtList : (I) -> java.util.Optional
    - net.minecraft.nbt.visitor.StringNbtWriter : () -> java.lang.String
    - net.minecraft.server.dedicated.AbstractPropertiesHandler : (java.lang.String, java.lang.String) -> java.lang.String
    - net.minecraft.server.filter.FilteredMessage : () -> java.lang.String
    - net.minecraft.server.rcon.BufferHelper : ([B, I, I) -> java.lang.String
  использование: client/gui/widget/ColorPicker.java, client/module/player/SwapWheel.java, client/module/render/ItemESP.java, client/module/render/ItemRadius.java, client/module/render/Tracers.java, client/render/CrosshairTextures.java
- method `glUniform2` (I, java.nio.IntBuffer) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- method `glUniform3` (I, java.nio.IntBuffer) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- method `glUniform4` (I, java.nio.IntBuffer) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- method `lineWidth` (F) -> V  =>  УДАЛЁН из RenderSystem; одноимённые существуют в:
    - net.minecraft.client.render.VertexConsumer : (F) -> net.minecraft.client.render.VertexConsumer
  использование: client/render/DepthState.java
- method `recordRenderCall` (com.mojang.blaze3d.systems.RenderCall) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/IconAtlasLoader.java
- method `renderCrosshair` (I) -> V  =>  УДАЛЁН из RenderSystem; одноимённые существуют в:
    - net.minecraft.client.gui.hud.InGameHud : (net.minecraft.client.gui.DrawContext, net.minecraft.client.render.RenderTickCounter) -> V
  использование: client/render/CrosshairTextures.java
- method `setProjectionMatrix` (org.joml.Matrix4f, com.mojang.blaze3d.systems.ProjectionType) -> V  =>  `setProjectionMatrix` (com.mojang.blaze3d.buffers.GpuBufferSlice, com.mojang.blaze3d.systems.ProjectionType) -> V
  использование: client/module/visual/SkyShader.java, client/render/OverlayFramebuffers.java
- method `setShader` (net.minecraft.client.gl.ShaderProgram) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/SwapWheelEditor.java, client/module/player/SwapWheel.java, client/module/render/ItemRadius.java, client/module/render/Tracers.java, client/module/render/Trajectories.java, client/module/visual/AttackEffects.java ...
- method `setShaderColor` (F, F, F, F) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/render/ShowInvisible.java, client/render/ChamsRenderHooks.java, client/render/ItemIconCache.java, client/render/RotationBuffer.java
- method `setShaderTexture` (I, net.minecraft.util.Identifier) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/render/Tracers.java, client/render/OverlayFramebuffers.java, client/render/RoundedTextureShader.java, client/render/ShapeShader.java, client/render/TextShader.java
- method `viewport` (I, I, I, I) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/OverlayFramebuffers.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java

## MinecraftClient
- method `getStatusEffectSpriteManager` () -> net.minecraft.client.texture.StatusEffectSpriteManager  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/api/StatusEffectIcon.java, client/gui/hud/NotificationsHud.java
- field `entityRenderDispatcher` : net.minecraft.client.render.entity.EntityRenderDispatcher  =>  `entityRenderManager` : net.minecraft.client.render.entity.EntityRenderManager
  использование: client/render/WorldRenderHooks.java

## TextRenderer
- method `drawLayer` (java.lang.String, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I, Z) -> F  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/TextPainter.java
- method `draw` (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> I  =>  `draw` (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
  использование: client/render/NameTagRenderer.java
- method `draw` (java.lang.String, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> I  =>  `draw` (java.lang.String, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
  использование: client/render/NameTagRenderer.java
- method `draw` (net.minecraft.text.Text, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> I  =>  `draw` (net.minecraft.text.Text, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
  использование: client/render/NameTagRenderer.java
- method `drawLayer` (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I, Z) -> F  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/TextPainter.java
- method `draw` (net.minecraft.text.Text, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I, Z) -> I  =>  УДАЛЁН из TextRenderer; одноимённые существуют в:
    - com.mojang.blaze3d.systems.RenderPass : (I, I) -> V
    - net.minecraft.client.font.BakedGlyphImpl : (Z, F, F, F, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z, I) -> V
    - net.minecraft.client.font.DrawnSpriteGlyph : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, F, F, F, I) -> V
    - net.minecraft.client.font.MultilineText : (net.minecraft.client.font.Alignment, I, I, I, net.minecraft.client.font.DrawnTextConsumer) -> I
    - net.minecraft.client.font.TextRenderer : (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawer$1 : (net.minecraft.client.font.TextDrawable) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawable : (net.minecraft.client.font.TextRenderer$GlyphDrawer) -> V
    - net.minecraft.client.gui.CubeMapRenderer : (net.minecraft.client.MinecraftClient, F, F) -> V
    - net.minecraft.client.gui.LogoDrawer : (net.minecraft.client.gui.DrawContext, I, F) -> V
  использование: client/render/NameTagRenderer.java

## TextRenderer$Drawer
- method `drawLayer` (F) -> F  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/TextPainter.java

## Framebuffer
- method `clear` () -> V  =>  УДАЛЁН из Framebuffer; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementManager : () -> V
    - net.minecraft.client.font.FontManager$Fonts : () -> V
    - net.minecraft.client.font.FontStorage : () -> V
    - net.minecraft.client.font.GlyphBaker : () -> V
    - net.minecraft.client.font.GlyphContainer : () -> V
    - net.minecraft.client.gl.DynamicUniformStorage : () -> V
    - net.minecraft.client.gl.DynamicUniforms : () -> V
    - net.minecraft.client.gui.hud.BossBarHud : () -> V
    - net.minecraft.client.gui.hud.ChatHud : (Z) -> V
  использование: client/render/BoxGlowEffect.java, client/render/ItemIconCache.java, client/render/OverlayFramebuffers.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java
- method `setTexFilter` (I, Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/OverlayFramebuffers.java
- method `beginWrite` (Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/FramebufferBindHook.java, client/render/ItemIconCache.java, client/render/MipmapCapture.java, client/render/OverlayFramebuffers.java ...
- method `setClearColor` (F, F, F, F) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/BoxGlowEffect.java, client/render/OverlayFramebuffers.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java
- method `draw` (I, I) -> V  =>  `blitToScreen` () -> V
  использование: client/render/BlurEffect.java, client/render/ItemIconCache.java, client/render/MipmapCapture.java, client/render/OverlayFramebuffers.java, client/render/PlayerOutlineEffect.java
- method `endWrite` () -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/OverlayFramebuffers.java
- method `getColorAttachment` () -> I  =>  `getColorAttachment` () -> com.mojang.blaze3d.textures.GpuTexture
  использование: client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/ItemIconCache.java, client/render/MipmapCapture.java, client/render/OverlayFramebuffers.java, client/render/PlayerOutlineEffect.java ...
- method `setTexFilter` (I) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/OverlayFramebuffers.java
- field `fbo` : I  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/ItemIconCache.java, client/render/SnapshotFramebuffer.java, client/util/ViewModelController.java

## GlUniform
- method `set` (I, F) -> V  =>  УДАЛЁН из GlUniform; одноимённые существуют в:
    - net.minecraft.client.font.FreeTypeUtil : (org.lwjgl.util.freetype.FT_Vector, F, F) -> org.lwjgl.util.freetype.FT_Vector
    - net.minecraft.client.gl.GlobalSettings : (I, I, D, J, net.minecraft.client.render.RenderTickCounter, I, net.minecraft.client.render.Camera, Z) -> V
    - net.minecraft.client.gl.PostEffectProcessor$FramebufferSet : (net.minecraft.util.Identifier, net.minecraft.client.util.Handle) -> V
    - net.minecraft.client.gl.ShaderProgram : (java.util.List, java.util.List) -> V
    - net.minecraft.client.gui.hud.DebugHud : ([J, net.minecraft.util.profiler.log.DebugSampleType) -> V
    - net.minecraft.client.gui.screen.pack.PackListWidget : (java.util.stream.Stream, net.minecraft.client.gui.screen.pack.ResourcePackOrganizer$AbstractPack) -> V
    - net.minecraft.client.gui.widget.EntryListWidget$Entries : (I, java.lang.Object) -> java.lang.Object
    - net.minecraft.client.option.ServerList : (I, net.minecraft.client.network.ServerInfo) -> V
    - net.minecraft.client.option.SimpleOption$CyclingCallbacks$ValueSetter : (net.minecraft.client.option.SimpleOption, java.lang.Object) -> V
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- method `set` (net.minecraft.client.gl.ShaderProgramDefinition$Uniform) -> V  =>  УДАЛЁН из GlUniform; одноимённые существуют в:
    - net.minecraft.client.font.FreeTypeUtil : (org.lwjgl.util.freetype.FT_Vector, F, F) -> org.lwjgl.util.freetype.FT_Vector
    - net.minecraft.client.gl.GlobalSettings : (I, I, D, J, net.minecraft.client.render.RenderTickCounter, I, net.minecraft.client.render.Camera, Z) -> V
    - net.minecraft.client.gl.PostEffectProcessor$FramebufferSet : (net.minecraft.util.Identifier, net.minecraft.client.util.Handle) -> V
    - net.minecraft.client.gl.ShaderProgram : (java.util.List, java.util.List) -> V
    - net.minecraft.client.gui.hud.DebugHud : ([J, net.minecraft.util.profiler.log.DebugSampleType) -> V
    - net.minecraft.client.gui.screen.pack.PackListWidget : (java.util.stream.Stream, net.minecraft.client.gui.screen.pack.ResourcePackOrganizer$AbstractPack) -> V
    - net.minecraft.client.gui.widget.EntryListWidget$Entries : (I, java.lang.Object) -> java.lang.Object
    - net.minecraft.client.option.ServerList : (I, net.minecraft.client.network.ServerInfo) -> V
    - net.minecraft.client.option.SimpleOption$CyclingCallbacks$ValueSetter : (net.minecraft.client.option.SimpleOption, java.lang.Object) -> V
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- method `set` (java.util.List, I) -> V  =>  УДАЛЁН из GlUniform; одноимённые существуют в:
    - net.minecraft.client.font.FreeTypeUtil : (org.lwjgl.util.freetype.FT_Vector, F, F) -> org.lwjgl.util.freetype.FT_Vector
    - net.minecraft.client.gl.GlobalSettings : (I, I, D, J, net.minecraft.client.render.RenderTickCounter, I, net.minecraft.client.render.Camera, Z) -> V
    - net.minecraft.client.gl.PostEffectProcessor$FramebufferSet : (net.minecraft.util.Identifier, net.minecraft.client.util.Handle) -> V
    - net.minecraft.client.gl.ShaderProgram : (java.util.List, java.util.List) -> V
    - net.minecraft.client.gui.hud.DebugHud : ([J, net.minecraft.util.profiler.log.DebugSampleType) -> V
    - net.minecraft.client.gui.screen.pack.PackListWidget : (java.util.stream.Stream, net.minecraft.client.gui.screen.pack.ResourcePackOrganizer$AbstractPack) -> V
    - net.minecraft.client.gui.widget.EntryListWidget$Entries : (I, java.lang.Object) -> java.lang.Object
    - net.minecraft.client.option.ServerList : (I, net.minecraft.client.network.ServerInfo) -> V
    - net.minecraft.client.option.SimpleOption$CyclingCallbacks$ValueSetter : (net.minecraft.client.option.SimpleOption, java.lang.Object) -> V
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java ...
- field `count` : I  =>  УДАЛЁН из GlUniform; одноимённые существуют в:
    - net.minecraft.client.font.TextHandler$LineBreakingVisitor : : I
    - net.minecraft.client.gl.GlDebug$DebugMessage : : I
    - net.minecraft.client.session.report.ContextMessageCollector$ContextMessage : : I
    - net.minecraft.data.recipe.ShapedRecipeJsonBuilder : : I
    - net.minecraft.data.recipe.StonecuttingRecipeJsonBuilder : : I
    - net.minecraft.datafixer.fix.ItemStackComponentizationFix$StackData : : I
    - net.minecraft.entity.ai.pathing.PathMinHeap : : I
    - net.minecraft.item.ItemStack : : I
    - net.minecraft.loot.function.EnchantedCountIncreaseLootFunction : : net.minecraft.loot.provider.number.LootNumberProvider
  использование: client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java ...

## PostEffectPass
- method `render` (net.minecraft.client.render.FrameGraphBuilder, java.util.Map, org.joml.Matrix4f) -> V  =>  `render` (net.minecraft.client.render.FrameGraphBuilder, java.util.Map, com.mojang.blaze3d.buffers.GpuBufferSlice) -> V
  использование: client/module/visual/Bloom.java, client/module/visual/Saturation.java

## ShaderLoader
- method `getOrCreateProgram` (net.minecraft.client.gl.ShaderProgramKey) -> net.minecraft.client.gl.ShaderProgram  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/MotionBlur.java

## ShaderProgram
- method `addSamplerTexture` (java.lang.String, I) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/JumpCircles.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java

## DrawContext
- method `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, java.lang.String, I, I, I) -> I  =>  `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, java.lang.String, I, I, I) -> V
  использование: client/gui/widget/TextFieldAccess.java, client/render/TabListHooks.java
- method `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, net.minecraft.text.Text, I, I, I) -> I  =>  `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, net.minecraft.text.Text, I, I, I) -> V
  использование: client/gui/widget/TextFieldAccess.java, client/render/TabListHooks.java
- method `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, net.minecraft.text.OrderedText, I, I, I) -> I  =>  `drawTextWithShadow` (net.minecraft.client.font.TextRenderer, net.minecraft.text.OrderedText, I, I, I) -> V
  использование: client/gui/widget/TextFieldAccess.java, client/render/TabListHooks.java
- method `fill` (net.minecraft.client.render.RenderLayer, I, I, I, I, I, I) -> V  =>  `fill` (com.mojang.blaze3d.pipeline.RenderPipeline, I, I, I, I, I) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/TextFieldAccess.java, client/module/render/AuctionHelper.java, client/module/render/ItemColor.java, client/module/render/ResourceFinder.java ...
- method `drawItem` (net.minecraft.entity.LivingEntity, net.minecraft.world.World, net.minecraft.item.ItemStack, I, I, I) -> V  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - net.minecraft.client.gui.DrawContext : (net.minecraft.entity.LivingEntity, net.minecraft.item.ItemStack, I, I, I) -> V
    - net.minecraft.client.gui.screen.ingame.HandledScreen : (net.minecraft.client.gui.DrawContext, net.minecraft.item.ItemStack, I, I, java.lang.String) -> V
    - net.minecraft.client.gui.tooltip.BundleTooltipComponent : (I, I, I, java.util.List, I, net.minecraft.client.font.TextRenderer, net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/render/ShulkerPreview.java, client/render/ItemIconCache.java
- method `drawItem` (net.minecraft.entity.LivingEntity, net.minecraft.world.World, net.minecraft.item.ItemStack, I, I, I, I) -> V  =>  `drawItem` (net.minecraft.entity.LivingEntity, net.minecraft.world.World, net.minecraft.item.ItemStack, I, I, I) -> V
  использование: client/module/render/ShulkerPreview.java, client/render/ItemIconCache.java
- method `drawItem` (net.minecraft.item.ItemStack, I, I, I, I) -> V  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - net.minecraft.client.gui.DrawContext : (net.minecraft.entity.LivingEntity, net.minecraft.item.ItemStack, I, I, I) -> V
    - net.minecraft.client.gui.screen.ingame.HandledScreen : (net.minecraft.client.gui.DrawContext, net.minecraft.item.ItemStack, I, I, java.lang.String) -> V
    - net.minecraft.client.gui.tooltip.BundleTooltipComponent : (I, I, I, java.util.List, I, net.minecraft.client.font.TextRenderer, net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/render/ShulkerPreview.java, client/render/ItemIconCache.java
- method `drawText` (net.minecraft.client.font.TextRenderer, net.minecraft.text.OrderedText, I, I, I, Z) -> I  =>  `drawText` (net.minecraft.client.font.TextRenderer, net.minecraft.text.OrderedText, I, I, I, Z) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextPainter.java, client/module/render/CompassCooldown.java, client/module/visual/Enhancer.java
- method `drawText` (net.minecraft.client.font.TextRenderer, java.lang.String, I, I, I, Z) -> I  =>  `drawText` (net.minecraft.client.font.TextRenderer, java.lang.String, I, I, I, Z) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextPainter.java, client/module/render/CompassCooldown.java, client/module/visual/Enhancer.java
- method `drawTooltip` (net.minecraft.client.font.TextRenderer, java.util.List, I, I, net.minecraft.client.gui.tooltip.TooltipPositioner, net.minecraft.util.Identifier) -> V  =>  `drawTooltipImmediately` (net.minecraft.client.font.TextRenderer, java.util.List, I, I, net.minecraft.client.gui.tooltip.TooltipPositioner, net.minecraft.util.Identifier) -> V
  использование: client/util/CoordsParser.java
- method `drawTooltip` (net.minecraft.client.font.TextRenderer, java.util.List, net.minecraft.client.gui.tooltip.TooltipPositioner, I, I) -> V  =>  `drawTooltip` (net.minecraft.client.font.TextRenderer, java.util.List, net.minecraft.client.gui.tooltip.TooltipPositioner, I, I, Z) -> V
  использование: client/util/CoordsParser.java
- method `drawText` (net.minecraft.client.font.TextRenderer, net.minecraft.text.Text, I, I, I, Z) -> I  =>  `drawText` (net.minecraft.client.font.TextRenderer, net.minecraft.text.Text, I, I, I, Z) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextPainter.java, client/module/render/CompassCooldown.java, client/module/visual/Enhancer.java
- method `getMatrices` () -> net.minecraft.client.util.math.MatrixStack  =>  `getMatrices` () -> org.joml.Matrix3x2fStack
  использование: client/gui/hud/HotbarHud.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/ContextMenu.java, client/gui/widget/HudEditorOverlay.java, client/gui/widget/NotificationToast.java, client/gui/widget/ProfileBar.java ...
- method `draw` () -> V  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - com.mojang.blaze3d.systems.RenderPass : (I, I) -> V
    - net.minecraft.client.font.BakedGlyphImpl : (Z, F, F, F, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z, I) -> V
    - net.minecraft.client.font.DrawnSpriteGlyph : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, F, F, F, I) -> V
    - net.minecraft.client.font.MultilineText : (net.minecraft.client.font.Alignment, I, I, I, net.minecraft.client.font.DrawnTextConsumer) -> I
    - net.minecraft.client.font.TextRenderer : (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawer$1 : (net.minecraft.client.font.TextDrawable) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawable : (net.minecraft.client.font.TextRenderer$GlyphDrawer) -> V
    - net.minecraft.client.gui.CubeMapRenderer : (net.minecraft.client.MinecraftClient, F, F) -> V
    - net.minecraft.client.gui.LogoDrawer : (net.minecraft.client.gui.DrawContext, I, F) -> V
  использование: client/api/CategoryIcon.java, client/api/Icon.java, client/api/ItemStackIcon.java, client/api/StatusEffectIcon.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/NotificationToast.java ...
- method `fill` (I, I, I, I, I, I) -> V  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - net.minecraft.client.gui.DrawContext : (I, I, I, I, I) -> V
    - net.minecraft.client.gui.hud.ChatHud$Backend : (I, I, I, I, I) -> V
    - net.minecraft.client.render.DrawStyle : (F) -> I
    - net.minecraft.client.render.chunk.ChunkOcclusionData : (Z) -> V
    - net.minecraft.item.GlassBottleItem : (net.minecraft.item.ItemStack, net.minecraft.entity.player.PlayerEntity, net.minecraft.item.ItemStack) -> net.minecraft.item.ItemStack
    - net.minecraft.recipe.InputSlotFiller : (net.minecraft.recipe.InputSlotFiller$Handler, I, I, java.util.List, java.util.List, net.minecraft.entity.player.PlayerInventory, net.minecraft.recipe.RecipeEntry, Z, Z) -> net.minecraft.screen.AbstractRecipeScreenHandler$PostFillAction
    - net.minecraft.structure.StructurePiece : (net.minecraft.world.StructureWorldAccess, net.minecraft.util.math.BlockBox, I, I, I, I, I, I) -> V
    - net.minecraft.structure.WoodlandMansionGenerator$FlagMatrix : (I, I, I, I, I) -> V
    - net.minecraft.util.FixedBufferInputStream : () -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/TextFieldAccess.java, client/module/render/AuctionHelper.java, client/module/render/ItemColor.java, client/module/render/ResourceFinder.java ...
- method `fill` (net.minecraft.client.render.RenderLayer, I, I, I, I, I) -> V  =>  `fill` (com.mojang.blaze3d.pipeline.RenderPipeline, net.minecraft.client.texture.TextureSetup, I, I, I, I) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/TextFieldAccess.java, client/module/render/AuctionHelper.java, client/module/render/ItemColor.java, client/module/render/ResourceFinder.java ...
- method `drawGuiTexture` (java.util.function.Function, net.minecraft.util.Identifier, I, I, I, I) -> V  =>  `drawGuiTexture` (com.mojang.blaze3d.pipeline.RenderPipeline, net.minecraft.util.Identifier, I, I, I, I) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextFieldAccess.java, client/module/player/ContainerHelper.java, client/render/CrosshairTextures.java, client/render/TabListHooks.java
- method `drawGuiTexture` (java.util.function.Function, net.minecraft.util.Identifier, I, I, I, I, I) -> V  =>  `drawGuiTexture` (com.mojang.blaze3d.pipeline.RenderPipeline, net.minecraft.util.Identifier, I, I, I, I, I) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextFieldAccess.java, client/module/player/ContainerHelper.java, client/render/CrosshairTextures.java, client/render/TabListHooks.java
- method `drawGuiTexture` (java.util.function.Function, net.minecraft.util.Identifier, I, I, I, I, I, I, I, I) -> V  =>  `drawGuiTexture` (com.mojang.blaze3d.pipeline.RenderPipeline, net.minecraft.util.Identifier, I, I, I, I, I, I, I, I, I) -> V
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextFieldAccess.java, client/module/player/ContainerHelper.java, client/render/CrosshairTextures.java, client/render/TabListHooks.java
- method `draw` (java.util.function.Consumer) -> V  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - com.mojang.blaze3d.systems.RenderPass : (I, I) -> V
    - net.minecraft.client.font.BakedGlyphImpl : (Z, F, F, F, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z, I) -> V
    - net.minecraft.client.font.DrawnSpriteGlyph : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, F, F, F, I) -> V
    - net.minecraft.client.font.MultilineText : (net.minecraft.client.font.Alignment, I, I, I, net.minecraft.client.font.DrawnTextConsumer) -> I
    - net.minecraft.client.font.TextRenderer : (net.minecraft.text.OrderedText, F, F, I, Z, org.joml.Matrix4f, net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.font.TextRenderer$TextLayerType, I, I) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawer$1 : (net.minecraft.client.font.TextDrawable) -> V
    - net.minecraft.client.font.TextRenderer$GlyphDrawable : (net.minecraft.client.font.TextRenderer$GlyphDrawer) -> V
    - net.minecraft.client.gui.CubeMapRenderer : (net.minecraft.client.MinecraftClient, F, F) -> V
    - net.minecraft.client.gui.LogoDrawer : (net.minecraft.client.gui.DrawContext, I, F) -> V
  использование: client/api/CategoryIcon.java, client/api/Icon.java, client/api/ItemStackIcon.java, client/api/StatusEffectIcon.java, client/gui/screen/ClickGuiScreen.java, client/gui/widget/NotificationToast.java ...
- field `itemRenderState` : net.minecraft.client.render.item.ItemRenderState  =>  УДАЛЁН из DrawContext; одноимённые существуют в:
    - net.minecraft.client.particle.CrackParticle$Factory : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.block.entity.state.BrushableBlockEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.entity.state.FlyingItemEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.entity.state.ItemDisplayEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.entity.state.ItemFrameEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.entity.state.ItemHolderEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
    - net.minecraft.client.render.entity.state.ItemStackEntityRenderState : : net.minecraft.client.render.item.ItemRenderState
  использование: client/render/ItemIconCache.java

## ChatHud
- method `getTextStyleAt` (D, D) -> net.minecraft.text.Style  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/util/CoordsParser.java

## ChatHudLine
- method `getIcon` () -> net.minecraft.client.gui.hud.MessageIndicator$Icon  =>  УДАЛЁН из ChatHudLine; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementDisplay : () -> net.minecraft.item.ItemStack
    - net.minecraft.client.realms.ServiceQuality : () -> net.minecraft.util.Identifier
    - net.minecraft.client.util.Icons : (net.minecraft.resource.ResourcePack, java.lang.String) -> net.minecraft.resource.InputSupplier
    - net.minecraft.item.ItemGroup : () -> net.minecraft.item.ItemStack
  использование: client/util/ChatSpamGuard.java

## Screen
- method `resize` (net.minecraft.client.MinecraftClient, I, I) -> V  =>  `resize` (I, I) -> V
  использование: client/render/OverlayFramebuffers.java
- method `init` (net.minecraft.client.MinecraftClient, I, I) -> V  =>  `init` (I, I) -> V
  использование: client/gui/screen/ClickGuiScreen.java
- field `tooltip` : net.minecraft.client.gui.screen.Screen$PositionedTooltip  =>  УДАЛЁН из Screen; одноимённые существуют в:
    - net.minecraft.client.gui.DrawContext$HoverType : : Z
    - net.minecraft.client.gui.screen.world.WorldScreenOptionGrid$OptionBuilder : : net.minecraft.text.Text
    - net.minecraft.client.gui.tooltip.TooltipState : : net.minecraft.client.gui.tooltip.Tooltip
    - net.minecraft.client.gui.widget.ButtonWidget$Builder : : net.minecraft.client.gui.tooltip.Tooltip
    - net.minecraft.client.gui.widget.CheckboxWidget$Builder : : net.minecraft.client.gui.tooltip.Tooltip
    - net.minecraft.client.gui.widget.ClickableWidget : : net.minecraft.client.gui.tooltip.TooltipState
    - net.minecraft.client.gui.widget.TextIconButtonWidget$Builder : : net.minecraft.text.Text
    - net.minecraft.client.realms.gui.screen.RealmsMainScreen$RealmSelectionListEntry : : net.minecraft.client.gui.tooltip.TooltipState
    - net.minecraft.client.realms.gui.screen.RealmsMainScreen$SnapshotEntry : : net.minecraft.client.gui.tooltip.TooltipState
  использование: client/module/render/ResourceFinder.java

## TextFieldWidget
- method `setRenderTextProvider` (java.util.function.BiFunction) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/util/TextFieldHooks.java

## Input
- field `movementForward` : F  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/movement/InvMove.java, client/module/player/AutoSwap.java
- field `movementSideways` : F  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/movement/InvMove.java, client/module/player/AutoSwap.java

## AbstractClientPlayerEntity
- field `clientWorld` : net.minecraft.client.world.ClientWorld  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/util/FakePlayerCopy.java

## KeyBinding
- method `getCategory` () -> java.lang.String  =>  `getCategory` () -> net.minecraft.client.option.KeyBinding$Category
  использование: client/util/FreeCamEntity.java

## Particle
- method `getType` () -> net.minecraft.client.particle.ParticleTextureSheet  =>  УДАЛЁН из Particle; одноимённые существуют в:
    - net.minecraft.block.entity.BlockEntity : () -> net.minecraft.block.entity.BlockEntityType
    - net.minecraft.client.font.FontLoader : () -> net.minecraft.client.font.FontType
    - net.minecraft.client.gl.GlDebug : (I) -> java.lang.String
    - net.minecraft.client.gl.UniformValue : () -> net.minecraft.client.gl.UniformValue$Type
    - net.minecraft.client.gui.Selectable : () -> net.minecraft.client.gui.Selectable$SelectionType
    - net.minecraft.client.gui.screen.advancement.AdvancementTab : () -> net.minecraft.client.gui.screen.advancement.AdvancementTabType
    - net.minecraft.client.render.item.property.select.SelectProperty : () -> net.minecraft.client.render.item.property.select.SelectProperty$Type
    - net.minecraft.client.session.report.log.ChatLogEntry : () -> net.minecraft.client.session.report.log.ChatLogEntry$Type
    - net.minecraft.client.texture.Scaling : () -> net.minecraft.client.texture.Scaling$Type
  использование: client/render/ParticleHooks.java
- method `render` (net.minecraft.client.render.VertexConsumer, net.minecraft.client.render.Camera, F) -> V  =>  УДАЛЁН из Particle; одноимённые существуют в:
    - net.minecraft.client.MinecraftClient : (Z) -> V
    - net.minecraft.client.font.TextDrawable : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z) -> V
    - net.minecraft.client.gl.PostEffectPass : (net.minecraft.client.render.FrameGraphBuilder, java.util.Map, com.mojang.blaze3d.buffers.GpuBufferSlice) -> V
    - net.minecraft.client.gl.PostEffectProcessor : (net.minecraft.client.gl.Framebuffer, net.minecraft.client.util.memory.ObjectAllocator) -> V
    - net.minecraft.client.gui.Drawable : (net.minecraft.client.gui.DrawContext, I, I, F) -> V
    - net.minecraft.client.gui.RotatingCubeMapRenderer : (net.minecraft.client.gui.DrawContext, I, I, Z) -> V
    - net.minecraft.client.gui.hud.BossBarHud : (net.minecraft.client.gui.DrawContext) -> V
    - net.minecraft.client.gui.hud.ChatHud : (net.minecraft.client.gui.hud.ChatHud$Backend, I, I, Z) -> V
    - net.minecraft.client.gui.hud.DebugHud : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/render/ParticleHooks.java

## Camera
- method `update` (net.minecraft.world.BlockView, net.minecraft.entity.Entity, Z, Z, F) -> V  =>  `update` (net.minecraft.world.World, net.minecraft.entity.Entity, Z, Z, F) -> V
  использование: client/module/player/ItemTracker.java, client/module/render/ItemESP.java, client/module/render/NameTags.java, client/module/render/PearlTracer.java, client/module/render/TntTimer.java, client/render/ChamsRenderHooks.java ...
- method `getPos` () -> net.minecraft.util.math.Vec3d  =>  УДАЛЁН из Camera; одноимённые существуют в:
    - net.minecraft.block.entity.BlockEntity : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.block.entity.SculkSpreadManager$Cursor : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.command.argument.PosArgument : (net.minecraft.server.command.ServerCommandSource) -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.TrackedPosition : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.brain.LookTarget : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.pathing.EntityNavigation : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.pathing.PathNode : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.player.BlockBreakingInfo : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.entity.vehicle.MinecartController : () -> net.minecraft.util.math.Vec3d
  использование: client/module/player/ItemTracker.java, client/module/render/ItemESP.java, client/module/render/NameTags.java, client/module/render/PearlTracer.java, client/module/render/TntTimer.java, client/module/visual/AttackEffects.java ...

## DiffuseLighting
- method `enableGuiDepthLighting` () -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/OverlayFramebuffers.java

## GameRenderer
- field `zoom` : F  =>  УДАЛЁН из GameRenderer; одноимённые существуют в:
    - net.minecraft.loot.function.ExplorationMapLootFunction : : B
    - net.minecraft.loot.function.ExplorationMapLootFunction$Builder : : B
  использование: client/render/GameRendererHooks.java

## RenderLayer
- method `getVertexFormat` () -> net.minecraft.client.render.VertexFormat  =>  `getVertexFormat` () -> com.mojang.blaze3d.vertex.VertexFormat
  использование: client/render/LayeredBufferSource.java
- method `getEntityTranslucent` (net.minecraft.util.Identifier) -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/ArmorLayerHook.java, client/render/ChamsRenderHooks.java, client/render/SpriteRenderLayers.java
- method `getLines` () -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - net.minecraft.client.font.MultilineText$2 : () -> java.util.List
    - net.minecraft.client.gui.EditBox : () -> java.lang.Iterable
    - net.minecraft.client.gui.tooltip.Tooltip : (net.minecraft.client.MinecraftClient) -> java.util.List
    - net.minecraft.client.render.entity.DisplayEntityRenderer$TextDisplayEntityRenderer : (net.minecraft.text.Text, I) -> net.minecraft.entity.decoration.DisplayEntity$TextDisplayEntity$TextLines
  использование: client/module/visual/HitboxChecks.java, client/render/EntityDispatcherHooks.java
- method `of` (java.lang.String, net.minecraft.client.render.VertexFormat, net.minecraft.client.render.VertexFormat$DrawMode, I, net.minecraft.client.render.RenderLayer$MultiPhaseParameters) -> net.minecraft.client.render.RenderLayer$MultiPhase  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - com.mojang.blaze3d.systems.VertexSorter : (com.mojang.blaze3d.systems.VertexSorter$SortKeyMapper) -> com.mojang.blaze3d.systems.VertexSorter
    - net.minecraft.block.BlockKeys : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.DecoratedPotPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.EyeblossomBlock$EyeblossomState : (Z) -> net.minecraft.block.EyeblossomBlock$EyeblossomState
    - net.minecraft.block.ShapeContext : (net.minecraft.entity.Entity) -> net.minecraft.block.ShapeContext
    - net.minecraft.block.SuspiciousStewIngredient : (net.minecraft.item.ItemConvertible) -> net.minecraft.block.SuspiciousStewIngredient
    - net.minecraft.block.entity.BannerPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.entity.BeehiveBlockEntity$BeeData : (net.minecraft.entity.Entity) -> net.minecraft.block.entity.BeehiveBlockEntity$BeeData
    - net.minecraft.block.jukebox.JukeboxSongs : (java.lang.String) -> net.minecraft.registry.RegistryKey
  использование: client/gui/hud/HotbarHud.java, client/module/player/ContainerHelper.java
- method `of` (java.lang.String, net.minecraft.client.render.VertexFormat, net.minecraft.client.render.VertexFormat$DrawMode, I, Z, Z, net.minecraft.client.render.RenderLayer$MultiPhaseParameters) -> net.minecraft.client.render.RenderLayer$MultiPhase  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - com.mojang.blaze3d.systems.VertexSorter : (com.mojang.blaze3d.systems.VertexSorter$SortKeyMapper) -> com.mojang.blaze3d.systems.VertexSorter
    - net.minecraft.block.BlockKeys : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.DecoratedPotPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.EyeblossomBlock$EyeblossomState : (Z) -> net.minecraft.block.EyeblossomBlock$EyeblossomState
    - net.minecraft.block.ShapeContext : (net.minecraft.entity.Entity) -> net.minecraft.block.ShapeContext
    - net.minecraft.block.SuspiciousStewIngredient : (net.minecraft.item.ItemConvertible) -> net.minecraft.block.SuspiciousStewIngredient
    - net.minecraft.block.entity.BannerPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.entity.BeehiveBlockEntity$BeeData : (net.minecraft.entity.Entity) -> net.minecraft.block.entity.BeehiveBlockEntity$BeeData
    - net.minecraft.block.jukebox.JukeboxSongs : (java.lang.String) -> net.minecraft.registry.RegistryKey
  использование: client/gui/hud/HotbarHud.java, client/module/player/ContainerHelper.java
- method `getEntityTranslucent` (net.minecraft.util.Identifier, Z) -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/ArmorLayerHook.java, client/render/ChamsRenderHooks.java, client/render/SpriteRenderLayers.java
- method `of` (net.minecraft.client.render.RenderPhase$ShaderProgram) -> net.minecraft.client.render.RenderLayer$MultiPhaseParameters  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - com.mojang.blaze3d.systems.VertexSorter : (com.mojang.blaze3d.systems.VertexSorter$SortKeyMapper) -> com.mojang.blaze3d.systems.VertexSorter
    - net.minecraft.block.BlockKeys : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.DecoratedPotPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.EyeblossomBlock$EyeblossomState : (Z) -> net.minecraft.block.EyeblossomBlock$EyeblossomState
    - net.minecraft.block.ShapeContext : (net.minecraft.entity.Entity) -> net.minecraft.block.ShapeContext
    - net.minecraft.block.SuspiciousStewIngredient : (net.minecraft.item.ItemConvertible) -> net.minecraft.block.SuspiciousStewIngredient
    - net.minecraft.block.entity.BannerPatterns : (java.lang.String) -> net.minecraft.registry.RegistryKey
    - net.minecraft.block.entity.BeehiveBlockEntity$BeeData : (net.minecraft.entity.Entity) -> net.minecraft.block.entity.BeehiveBlockEntity$BeeData
    - net.minecraft.block.jukebox.JukeboxSongs : (java.lang.String) -> net.minecraft.registry.RegistryKey
  использование: client/gui/hud/HotbarHud.java, client/module/player/ContainerHelper.java
- method `getGuiOverlay` () -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/TextFieldAccess.java
- method `getGuiTextured` (net.minecraft.util.Identifier) -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/hud/HotbarHud.java, client/gui/widget/TextFieldAccess.java, client/module/player/ContainerHelper.java, client/render/CrosshairTextures.java, client/render/TabListHooks.java
- method `getCrosshair` (net.minecraft.util.Identifier) -> net.minecraft.client.render.RenderLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/CrosshairTextures.java
- field `vertexFormat` : net.minecraft.client.render.VertexFormat  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - net.minecraft.client.gl.VertexBufferManager$AllocatedBuffer : : com.mojang.blaze3d.vertex.VertexFormat
    - net.minecraft.client.render.BufferBuilder : : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/render/LayeredBufferSource.java
- field `CROSSHAIR` : java.util.function.Function  =>  УДАЛЁН из RenderLayer; одноимённые существуют в:
    - net.minecraft.client.gl.RenderPipelines : : com.mojang.blaze3d.pipeline.RenderPipeline
    - net.minecraft.client.gui.cursor.StandardCursors : : net.minecraft.client.gui.cursor.Cursor
  использование: client/render/CrosshairTextures.java

## RenderTickCounter
- method `getTickDelta` (Z) -> F  =>  `getTickProgress` (Z) -> F
  использование: client/module/client/StreamBypass.java

## Tessellator
- method `begin` (net.minecraft.client.render.VertexFormat$DrawMode, net.minecraft.client.render.VertexFormat) -> net.minecraft.client.render.BufferBuilder  =>  `begin` (com.mojang.blaze3d.vertex.VertexFormat$DrawMode, com.mojang.blaze3d.vertex.VertexFormat) -> net.minecraft.client.render.BufferBuilder
  использование: client/gui/widget/SwapWheelEditor.java, client/module/movement/FakeLag.java, client/module/player/SwapWheel.java, client/module/render/BlockESP.java, client/module/render/ItemRadius.java, client/module/render/ResourceFinder.java ...

## VertexConsumer
- method `vertex` (org.joml.Matrix4f, F, F, F) -> net.minecraft.client.render.VertexConsumer  =>  `vertex` (org.joml.Matrix4fc, F, F, F) -> net.minecraft.client.render.VertexConsumer
  использование: client/render/AtlasSprite.java, client/render/ColoredVertexConsumer.java, client/render/NoopVertexConsumer.java, client/render/TextVertexConsumer.java, client/render/VertexConsumerWrapper.java
- method `vertex` (org.joml.Vector3f) -> net.minecraft.client.render.VertexConsumer  =>  `vertex` (org.joml.Vector3fc) -> net.minecraft.client.render.VertexConsumer
  использование: client/render/AtlasSprite.java, client/render/ColoredVertexConsumer.java, client/render/NoopVertexConsumer.java, client/render/TextVertexConsumer.java, client/render/VertexConsumerWrapper.java

## VertexConsumerProvider
- method `getBuffer` (net.minecraft.client.render.RenderLayer) -> net.minecraft.client.render.VertexConsumer  =>  УДАЛЁН из VertexConsumerProvider; одноимённые существуют в:
    - net.minecraft.client.render.BuiltBuffer : () -> java.nio.ByteBuffer
    - net.minecraft.client.render.VertexConsumerProvider : (net.minecraft.client.render.RenderLayer) -> net.minecraft.client.render.VertexConsumer
    - net.minecraft.client.sound.ChannelList : () -> java.nio.ByteBuffer
    - net.minecraft.client.util.BufferAllocator$CloseableBuffer : () -> java.nio.ByteBuffer
  использование: client/module/visual/HitboxChecks.java, client/render/ChamsRenderHooks.java, client/render/EntityDispatcherHooks.java, client/render/ImmediateBufferSource.java, client/render/LayeredBufferSource.java

## VertexFormats
- field `POSITION_TEXTURE_COLOR` : net.minecraft.client.render.VertexFormat  =>  `POSITION_TEXTURE_COLOR` : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/module/render/Tracers.java, client/module/visual/TargetESP.java, client/render/RoundedTextureShader.java, client/render/TextShader.java
- field `POSITION_COLOR` : net.minecraft.client.render.VertexFormat  =>  `POSITION_COLOR` : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/gui/widget/SwapWheelEditor.java, client/module/movement/FakeLag.java, client/module/player/SwapWheel.java, client/module/render/BlockESP.java, client/module/render/ItemRadius.java, client/module/render/ResourceFinder.java ...
- field `POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL` : net.minecraft.client.render.VertexFormat  =>  `POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL` : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/render/LayeredBufferSource.java
- field `POSITION_TEXTURE` : net.minecraft.client.render.VertexFormat  =>  `POSITION_TEXTURE` : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/module/render/Trajectories.java, client/module/visual/AttackEffects.java, client/module/visual/JumpCircles.java, client/render/OverlayFramebuffers.java, client/render/ShapeShader.java, client/render/SvgShader.java
- field `POSITION` : net.minecraft.client.render.VertexFormat  =>  `POSITION` : com.mojang.blaze3d.vertex.VertexFormat
  использование: client/module/visual/MotionBlur.java, client/module/visual/SkyShader.java, client/render/BlurEffect.java, client/render/BoxGlowEffect.java, client/render/PlayerOutlineEffect.java, client/render/PlayerOutlineMaskEffect.java

## VertexRendering
- method `drawBox` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumer, D, D, D, D, D, D, F, F, F, F) -> V  =>  УДАЛЁН из VertexRendering; одноимённые существуют в:
    - net.minecraft.client.gui.widget.ScrollableTextFieldWidget : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/visual/HitboxChecks.java
- method `drawBox` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumer, D, D, D, D, D, D, F, F, F, F, F, F, F) -> V  =>  УДАЛЁН из VertexRendering; одноимённые существуют в:
    - net.minecraft.client.gui.widget.ScrollableTextFieldWidget : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/visual/HitboxChecks.java
- method `drawBox` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumer, net.minecraft.util.math.Box, F, F, F, F) -> V  =>  УДАЛЁН из VertexRendering; одноимённые существуют в:
    - net.minecraft.client.gui.widget.ScrollableTextFieldWidget : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/visual/HitboxChecks.java
- method `drawVector` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumer, org.joml.Vector3f, net.minecraft.util.math.Vec3d, I) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/visual/HitboxChecks.java

## WorldBorderRendering
- method `render` (net.minecraft.world.border.WorldBorder, net.minecraft.util.math.Vec3d, D, D) -> V  =>  `render` (net.minecraft.client.render.state.WorldBorderRenderState, net.minecraft.util.math.Vec3d, D, D) -> V
  использование: client/render/WorldRenderHooks.java

## WorldRenderer
- method `render` (net.minecraft.client.util.ObjectAllocator, net.minecraft.client.render.RenderTickCounter, Z, net.minecraft.client.render.Camera, net.minecraft.client.render.GameRenderer, org.joml.Matrix4f, org.joml.Matrix4f) -> V  =>  `render` (net.minecraft.client.util.memory.ObjectAllocator, net.minecraft.client.render.RenderTickCounter, Z, net.minecraft.client.render.Camera, org.joml.Matrix4f, org.joml.Matrix4f, org.joml.Matrix4f, com.mojang.blaze3d.buffers.GpuBufferSlice, org.joml.Vector4f, Z) -> V
  использование: client/render/WorldRenderHooks.java
- method `renderLayer` (net.minecraft.client.render.RenderLayer, D, D, D, org.joml.Matrix4f, org.joml.Matrix4f) -> V  =>  УДАЛЁН из WorldRenderer; одноимённые существуют в:
    - net.minecraft.client.particle.ElderGuardianParticleRenderer$State : () -> net.minecraft.client.render.RenderLayer
    - net.minecraft.client.render.block.entity.BannerBlockEntityRenderer : (net.minecraft.client.texture.SpriteHolder, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I, I, net.minecraft.client.model.Model, java.lang.Object, net.minecraft.client.util.SpriteIdentifier, net.minecraft.util.DyeColor, net.minecraft.client.render.command.ModelCommandRenderer$CrumblingOverlayCommand) -> V
    - net.minecraft.client.render.command.OrderedRenderCommandQueueImpl$BlockStateModelCommand : () -> net.minecraft.client.render.RenderLayer
    - net.minecraft.client.render.command.OrderedRenderCommandQueueImpl$ItemCommand : () -> net.minecraft.client.render.RenderLayer
  использование: client/render/WorldRenderHooks.java
- field `frustum` : net.minecraft.client.render.Frustum  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/WorldRenderHooks.java
- field `entityRenderDispatcher` : net.minecraft.client.render.entity.EntityRenderDispatcher  =>  `entityRenderManager` : net.minecraft.client.render.entity.EntityRenderManager
  использование: client/render/WorldRenderHooks.java

## EntityRenderDispatcher  (renamed -> EntityRenderManager)
- method `render` (net.minecraft.entity.Entity, D, D, D, F, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I, net.minecraft.client.render.entity.EntityRenderer) -> V  =>  УДАЛЁН из EntityRenderManager; одноимённые существуют в:
    - net.minecraft.client.MinecraftClient : (Z) -> V
    - net.minecraft.client.font.TextDrawable : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z) -> V
    - net.minecraft.client.gl.PostEffectPass : (net.minecraft.client.render.FrameGraphBuilder, java.util.Map, com.mojang.blaze3d.buffers.GpuBufferSlice) -> V
    - net.minecraft.client.gl.PostEffectProcessor : (net.minecraft.client.gl.Framebuffer, net.minecraft.client.util.memory.ObjectAllocator) -> V
    - net.minecraft.client.gui.Drawable : (net.minecraft.client.gui.DrawContext, I, I, F) -> V
    - net.minecraft.client.gui.RotatingCubeMapRenderer : (net.minecraft.client.gui.DrawContext, I, I, Z) -> V
    - net.minecraft.client.gui.hud.BossBarHud : (net.minecraft.client.gui.DrawContext) -> V
    - net.minecraft.client.gui.hud.ChatHud : (net.minecraft.client.gui.hud.ChatHud$Backend, I, I, Z) -> V
    - net.minecraft.client.gui.hud.DebugHud : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/render/ShowInvisible.java, client/render/EntityDispatcherHooks.java, client/render/WorldRenderHooks.java, client/util/FakePlayerCopy.java
- method `render` (net.minecraft.entity.Entity, D, D, D, F, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I) -> V  =>  УДАЛЁН из EntityRenderManager; одноимённые существуют в:
    - net.minecraft.client.MinecraftClient : (Z) -> V
    - net.minecraft.client.font.TextDrawable : (org.joml.Matrix4f, net.minecraft.client.render.VertexConsumer, I, Z) -> V
    - net.minecraft.client.gl.PostEffectPass : (net.minecraft.client.render.FrameGraphBuilder, java.util.Map, com.mojang.blaze3d.buffers.GpuBufferSlice) -> V
    - net.minecraft.client.gl.PostEffectProcessor : (net.minecraft.client.gl.Framebuffer, net.minecraft.client.util.memory.ObjectAllocator) -> V
    - net.minecraft.client.gui.Drawable : (net.minecraft.client.gui.DrawContext, I, I, F) -> V
    - net.minecraft.client.gui.RotatingCubeMapRenderer : (net.minecraft.client.gui.DrawContext, I, I, Z) -> V
    - net.minecraft.client.gui.hud.BossBarHud : (net.minecraft.client.gui.DrawContext) -> V
    - net.minecraft.client.gui.hud.ChatHud : (net.minecraft.client.gui.hud.ChatHud$Backend, I, I, Z) -> V
    - net.minecraft.client.gui.hud.DebugHud : (net.minecraft.client.gui.DrawContext) -> V
  использование: client/module/render/ShowInvisible.java, client/render/EntityDispatcherHooks.java, client/render/WorldRenderHooks.java, client/util/FakePlayerCopy.java
- field `world` : net.minecraft.world.World  =>  УДАЛЁН из EntityRenderManager; одноимённые существуют в:
    - net.minecraft.block.ComposterBlock$ComposterInventory : : net.minecraft.world.WorldAccess
    - net.minecraft.block.ComposterBlock$FullComposterInventory : : net.minecraft.world.WorldAccess
    - net.minecraft.block.RailPlacementHelper : : net.minecraft.world.World
    - net.minecraft.block.SideChaining$Neighbors : : net.minecraft.world.WorldAccess
    - net.minecraft.block.entity.BlockEntity : : net.minecraft.world.World
    - net.minecraft.block.pattern.BlockPattern$BlockStateCacheLoader : : net.minecraft.world.WorldView
    - net.minecraft.block.pattern.CachedBlockPosition : : net.minecraft.world.WorldView
    - net.minecraft.block.piston.PistonHandler : : net.minecraft.world.World
    - net.minecraft.client.MinecraftClient : : net.minecraft.client.world.ClientWorld
  использование: client/module/render/ShowInvisible.java, client/render/EntityDispatcherHooks.java, client/render/WorldRenderHooks.java, client/util/FakePlayerCopy.java

## EntityRenderer
- method `render` (net.minecraft.client.render.entity.state.EntityRenderState, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I) -> V  =>  `render` (net.minecraft.client.render.entity.state.EntityRenderState, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, net.minecraft.client.render.state.CameraRenderState) -> V
  использование: client/module/render/ShowInvisible.java, client/render/EntityDispatcherHooks.java, client/render/NameTagVisibilityHook.java
- field `state` : net.minecraft.client.render.entity.state.EntityRenderState  =>  УДАЛЁН из EntityRenderer; одноимённые существуют в:
    - com.mojang.blaze3d.opengl.GlStateManager$CapabilityTracker : : Z
    - net.minecraft.block.ComposterBlock$ComposterInventory : : net.minecraft.block.BlockState
    - net.minecraft.block.ComposterBlock$FullComposterInventory : : net.minecraft.block.BlockState
    - net.minecraft.block.EyeblossomBlock : : net.minecraft.block.EyeblossomBlock$EyeblossomState
    - net.minecraft.block.RailPlacementHelper : : net.minecraft.block.BlockState
    - net.minecraft.block.entity.SculkCatalystBlockEntity$Listener : : net.minecraft.block.BlockState
    - net.minecraft.block.pattern.CachedBlockPosition : : net.minecraft.block.BlockState
    - net.minecraft.client.gui.DrawContext : : net.minecraft.client.gui.render.state.GuiRenderState
    - net.minecraft.client.gui.render.GuiRenderer : : net.minecraft.client.gui.render.state.GuiRenderState
  использование: client/module/render/ShowInvisible.java, client/render/EntityDispatcherHooks.java, client/render/NameTagVisibilityHook.java

## EquipmentRenderer
- method `render` (net.minecraft.client.render.entity.equipment.EquipmentModel$LayerType, net.minecraft.registry.RegistryKey, net.minecraft.client.model.Model, net.minecraft.item.ItemStack, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I) -> V  =>  `render` (net.minecraft.client.render.entity.equipment.EquipmentModel$LayerType, net.minecraft.registry.RegistryKey, net.minecraft.client.model.Model, java.lang.Object, net.minecraft.item.ItemStack, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I, I) -> V
  использование: client/render/ChamsRenderHooks.java
- method `render` (net.minecraft.client.render.entity.equipment.EquipmentModel$LayerType, net.minecraft.registry.RegistryKey, net.minecraft.client.model.Model, net.minecraft.item.ItemStack, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I, net.minecraft.util.Identifier) -> V  =>  `render` (net.minecraft.client.render.entity.equipment.EquipmentModel$LayerType, net.minecraft.registry.RegistryKey, net.minecraft.client.model.Model, java.lang.Object, net.minecraft.item.ItemStack, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I, net.minecraft.util.Identifier, I, I) -> V
  использование: client/render/ChamsRenderHooks.java

## EntityModelLayers
- field `PLAYER_INNER_ARMOR` : net.minecraft.client.render.entity.model.EntityModelLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/PlayerNameTagHooks.java
- field `PLAYER_OUTER_ARMOR` : net.minecraft.client.render.entity.model.EntityModelLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/PlayerNameTagHooks.java
- field `PLAYER_SLIM_INNER_ARMOR` : net.minecraft.client.render.entity.model.EntityModelLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/PlayerNameTagHooks.java
- field `PLAYER_SLIM_OUTER_ARMOR` : net.minecraft.client.render.entity.model.EntityModelLayer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/PlayerNameTagHooks.java

## HeldItemRenderer
- method `renderItem` (F, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider$Immediate, net.minecraft.client.network.ClientPlayerEntity, I) -> V  =>  `renderItem` (F, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, net.minecraft.client.network.ClientPlayerEntity, I) -> V
  использование: client/util/HeldItemHooks.java
- method `renderItem` (net.minecraft.entity.LivingEntity, net.minecraft.item.ItemStack, net.minecraft.item.ModelTransformationMode, Z, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I) -> V  =>  `renderItem` (net.minecraft.entity.LivingEntity, net.minecraft.item.ItemStack, net.minecraft.item.ItemDisplayContext, net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I) -> V
  использование: client/util/HeldItemHooks.java

## ItemRenderState
- method `render` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I, I) -> V  =>  `render` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I, I, I) -> V
  использование: client/render/ItemIconCache.java, client/render/ItemRenderEntry.java

## ItemRenderState$LayerRenderState
- method `render` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.VertexConsumerProvider, I, I) -> V  =>  `render` (net.minecraft.client.util.math.MatrixStack, net.minecraft.client.render.command.OrderedRenderCommandQueue, I, I, I) -> V
  использование: client/render/ItemIconCache.java, client/render/ItemRenderEntry.java

## ItemRenderer
- method `getArmorGlintConsumer` (net.minecraft.client.render.VertexConsumerProvider, net.minecraft.client.render.RenderLayer, Z) -> net.minecraft.client.render.VertexConsumer  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/ChamsRenderHooks.java

## AbstractTexture
- method `setFilter` (Z, Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/IconAtlasLoader.java
- method `getGlId` () -> I  =>  УДАЛЁН из AbstractTexture; одноимённые существуют в:
    - net.minecraft.client.texture.GlTexture : () -> I
  использование: client/render/IconAtlas.java
- method `setFilter` (net.minecraft.util.TriState, Z) -> V  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/IconAtlasLoader.java

## InputUtil
- method `isKeyPressed` (J, I) -> Z  =>  `isKeyPressed` (net.minecraft.client.util.Window, I) -> Z
  использование: client/module/player/AutoTool.java, client/util/FreeCamEntity.java, client/util/KeyBindings.java, client/util/KeyPressUtil.java

## MatrixStack
- method `multiply` (org.joml.Quaternionf) -> V  =>  `multiply` (org.joml.Quaternionfc) -> V
  использование: client/gui/hud/WaypointsHud.java, client/module/render/PearlTracer.java, client/module/render/Tracers.java, client/module/render/Trajectories.java, client/module/visual/HitboxChecks.java, client/module/visual/SwingAnimation.java ...
- method `isEmpty` () -> Z  =>  УДАЛЁН из MatrixStack; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementRequirements : () -> Z
    - net.minecraft.block.FlowerPotBlock : () -> Z
    - net.minecraft.client.gl.Defines : () -> Z
    - net.minecraft.client.gui.screen.multiplayer.SocialInteractionsPlayerListWidget : () -> Z
    - net.minecraft.client.model.ModelPart : () -> Z
    - net.minecraft.client.option.HotbarStorageEntry : () -> Z
    - net.minecraft.client.particle.ParticleRenderer : () -> Z
    - net.minecraft.client.realms.gui.screen.RealmsPendingInvitesScreen$PendingInvitationSelectionList : () -> Z
    - net.minecraft.client.realms.gui.screen.RealmsSelectWorldTemplateScreen$WorldTemplateObjectSelectionList : () -> Z
  использование: client/gui/hud/HudPanel.java, client/gui/widget/NotificationToast.java, client/gui/widget/RenderElement.java, client/gui/widget/TextFieldAccess.java, client/module/player/ItemTracker.java, client/module/render/BlockESP.java ...
- method `multiply` (org.joml.Quaternionf, F, F, F) -> V  =>  `multiply` (org.joml.Quaternionfc, F, F, F) -> V
  использование: client/gui/hud/WaypointsHud.java, client/module/render/PearlTracer.java, client/module/render/Tracers.java, client/module/render/Trajectories.java, client/module/visual/HitboxChecks.java, client/module/visual/SwingAnimation.java ...

## ComponentMap
- method `get` (net.minecraft.component.ComponentType) -> java.lang.Object  =>  УДАЛЁН из ComponentMap; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementManager : (net.minecraft.util.Identifier) -> net.minecraft.advancement.PlacedAdvancement
    - net.minecraft.block.MapColor : (I) -> net.minecraft.block.MapColor
    - net.minecraft.block.MapColor$Brightness : (I) -> net.minecraft.block.MapColor$Brightness
    - net.minecraft.block.ShulkerBoxBlock : (net.minecraft.util.DyeColor) -> net.minecraft.block.Block
    - net.minecraft.block.entity.BlockEntityType : (net.minecraft.world.BlockView, net.minecraft.util.math.BlockPos) -> net.minecraft.block.entity.BlockEntity
    - net.minecraft.client.data.TexturedModel$Factory : (net.minecraft.block.Block) -> net.minecraft.client.data.TexturedModel
    - net.minecraft.client.font.FontStorage$GlyphPair : (Z) -> java.util.function.Supplier
    - net.minecraft.client.font.GlyphContainer : (I) -> java.lang.Object
    - net.minecraft.client.font.GlyphProvider : (I) -> net.minecraft.client.font.BakedGlyph
  использование: client/render/ItemIconCache.java
- method `copy` (net.minecraft.component.ComponentType) -> net.minecraft.component.Component  =>  УДАЛЁН из ComponentMap; одноимённые существуют в:
    - net.minecraft.block.AbstractBlock$Settings : (net.minecraft.block.AbstractBlock) -> net.minecraft.block.AbstractBlock$Settings
    - net.minecraft.block.entity.SculkShriekerWarningManager : (net.minecraft.block.entity.SculkShriekerWarningManager) -> V
    - net.minecraft.client.data.TextureMap : (net.minecraft.client.data.TextureKey, net.minecraft.client.data.TextureKey) -> net.minecraft.client.data.TextureMap
    - net.minecraft.client.gui.widget.Positioner : () -> net.minecraft.client.gui.widget.Positioner
    - net.minecraft.client.realms.dto.RealmsRegionSelectionPreference : () -> net.minecraft.client.realms.dto.RealmsRegionSelectionPreference
    - net.minecraft.client.realms.dto.RealmsServer : () -> net.minecraft.client.realms.dto.RealmsServer
    - net.minecraft.client.realms.dto.RealmsSlot : () -> net.minecraft.client.realms.dto.RealmsSlot
    - net.minecraft.client.realms.dto.RealmsWorldOptions : () -> net.minecraft.client.realms.dto.RealmsWorldOptions
    - net.minecraft.client.render.entity.model.LoadedEntityModels : () -> net.minecraft.client.render.entity.model.LoadedEntityModels
  использование: client/render/ItemIconCache.java

## NbtComponent
- method `get` (com.mojang.serialization.MapDecoder) -> com.mojang.serialization.DataResult  =>  УДАЛЁН из NbtComponent; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementManager : (net.minecraft.util.Identifier) -> net.minecraft.advancement.PlacedAdvancement
    - net.minecraft.block.MapColor : (I) -> net.minecraft.block.MapColor
    - net.minecraft.block.MapColor$Brightness : (I) -> net.minecraft.block.MapColor$Brightness
    - net.minecraft.block.ShulkerBoxBlock : (net.minecraft.util.DyeColor) -> net.minecraft.block.Block
    - net.minecraft.block.entity.BlockEntityType : (net.minecraft.world.BlockView, net.minecraft.util.math.BlockPos) -> net.minecraft.block.entity.BlockEntity
    - net.minecraft.client.data.TexturedModel$Factory : (net.minecraft.block.Block) -> net.minecraft.client.data.TexturedModel
    - net.minecraft.client.font.FontStorage$GlyphPair : (Z) -> java.util.function.Supplier
    - net.minecraft.client.font.GlyphContainer : (I) -> java.lang.Object
    - net.minecraft.client.font.GlyphProvider : (I) -> net.minecraft.client.font.BakedGlyph
  использование: client/module/render/CompassCooldown.java, client/module/render/ShulkerPreview.java, client/util/SphereItems.java
- method `contains` (java.lang.String) -> Z  =>  УДАЛЁН из NbtComponent; одноимённые существуют в:
    - com.mojang.blaze3d.vertex.VertexFormat : (com.mojang.blaze3d.vertex.VertexFormatElement) -> Z
    - net.minecraft.client.gui.DrawContext$ScissorStack : (I, I) -> Z
    - net.minecraft.client.gui.ScreenRect : (I, I) -> Z
    - net.minecraft.client.util.math.Rect2i : (I, I) -> Z
    - net.minecraft.component.ComponentMap : (net.minecraft.component.ComponentType) -> Z
    - net.minecraft.component.ComponentHolder : (net.minecraft.component.ComponentType) -> Z
    - net.minecraft.component.type.ChargedProjectilesComponent : (net.minecraft.item.Item) -> Z
    - net.minecraft.data.tag.TagProvider$TagLookup : (net.minecraft.registry.tag.TagKey) -> Z
    - net.minecraft.entity.TypedEntityData : (java.lang.String) -> Z
  использование: client/module/render/CompassCooldown.java, client/module/render/ShulkerPreview.java
- method `get` (com.mojang.serialization.DynamicOps, com.mojang.serialization.MapDecoder) -> com.mojang.serialization.DataResult  =>  УДАЛЁН из NbtComponent; одноимённые существуют в:
    - net.minecraft.advancement.AdvancementManager : (net.minecraft.util.Identifier) -> net.minecraft.advancement.PlacedAdvancement
    - net.minecraft.block.MapColor : (I) -> net.minecraft.block.MapColor
    - net.minecraft.block.MapColor$Brightness : (I) -> net.minecraft.block.MapColor$Brightness
    - net.minecraft.block.ShulkerBoxBlock : (net.minecraft.util.DyeColor) -> net.minecraft.block.Block
    - net.minecraft.block.entity.BlockEntityType : (net.minecraft.world.BlockView, net.minecraft.util.math.BlockPos) -> net.minecraft.block.entity.BlockEntity
    - net.minecraft.client.data.TexturedModel$Factory : (net.minecraft.block.Block) -> net.minecraft.client.data.TexturedModel
    - net.minecraft.client.font.FontStorage$GlyphPair : (Z) -> java.util.function.Supplier
    - net.minecraft.client.font.GlyphContainer : (I) -> java.lang.Object
    - net.minecraft.client.font.GlyphProvider : (I) -> net.minecraft.client.font.BakedGlyph
  использование: client/module/render/CompassCooldown.java, client/module/render/ShulkerPreview.java, client/util/SphereItems.java

## PotionContentsComponent
- method `forEachEffect` (java.util.function.Consumer) -> V  =>  `forEachEffect` (java.util.function.Consumer, F) -> V
  использование: client/module/render/ResourceFinder.java
- method `apply` (net.minecraft.entity.LivingEntity) -> V  =>  `apply` (net.minecraft.entity.LivingEntity, F) -> V
  использование: client/module/player/ItemTracker.java

## Entity
- method `getPos` () -> net.minecraft.util.math.Vec3d  =>  УДАЛЁН из Entity; одноимённые существуют в:
    - net.minecraft.block.entity.BlockEntity : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.block.entity.SculkSpreadManager$Cursor : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.command.argument.PosArgument : (net.minecraft.server.command.ServerCommandSource) -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.TrackedPosition : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.brain.LookTarget : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.pathing.EntityNavigation : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.ai.pathing.PathNode : () -> net.minecraft.util.math.Vec3d
    - net.minecraft.entity.player.BlockBreakingInfo : () -> net.minecraft.util.math.BlockPos
    - net.minecraft.entity.vehicle.MinecartController : () -> net.minecraft.util.math.Vec3d
  использование: client/module/combat/AimAssist.java, client/module/combat/AutoCrystal.java, client/module/combat/Hitbox.java, client/module/combat/TriggerBot.java, client/module/movement/Speed.java, client/module/player/ItemTracker.java ...
- method `isRemoved` () -> Z  =>  УДАЛЁН из Entity; одноимённые существуют в:
    - net.minecraft.block.entity.BlockEntity : () -> Z
    - net.minecraft.entity.vehicle.VehicleInventory : () -> Z
    - net.minecraft.world.chunk.BlockEntityTickInvoker : () -> Z
    - net.minecraft.world.entity.UniquelyIdentifiable : () -> Z
  использование: client/module/combat/AutoCrystal.java, client/module/combat/CrystalTap.java, client/module/visual/TargetESP.java, client/render/WorldRenderHooks.java
- method `getWorld` () -> net.minecraft.world.World  =>  УДАЛЁН из Entity; одноимённые существуют в:
    - net.minecraft.block.entity.BlockEntity : () -> net.minecraft.world.World
    - net.minecraft.block.pattern.CachedBlockPosition : () -> net.minecraft.world.WorldView
    - net.minecraft.client.gui.hud.DebugHud : () -> net.minecraft.world.World
    - net.minecraft.client.network.ClientPlayNetworkHandler : () -> net.minecraft.client.world.ClientWorld
    - net.minecraft.client.render.BuiltChunkStorage : () -> net.minecraft.world.HeightLimitView
    - net.minecraft.entity.ai.pathing.PathContext : () -> net.minecraft.world.CollisionView
    - net.minecraft.entity.vehicle.MinecartController : () -> net.minecraft.world.World
    - net.minecraft.inventory.LootableInventory : () -> net.minecraft.world.World
    - net.minecraft.item.ItemUsageContext : () -> net.minecraft.world.World
  использование: client/util/EntityChecks.java
- method `writeCustomDataToNbt` (net.minecraft.nbt.NbtCompound) -> V  =>  `writeCustomData` (net.minecraft.storage.WriteView) -> V
  использование: client/util/FreeCamEntity.java
- method `readCustomDataFromNbt` (net.minecraft.nbt.NbtCompound) -> V  =>  `readCustomData` (net.minecraft.storage.ReadView) -> V
  использование: client/util/FreeCamEntity.java
- method `canMoveVoluntarily` () -> Z  =>  `canActVoluntarily` () -> Z
  использование: client/util/FreeCamEntity.java
- method `rotate` (F, F) -> V  =>  `rotate` (F, Z, F, Z) -> V
  использование: client/module/visual/AttackEffects.java, client/module/visual/TargetESP.java, client/render/CameraHooks.java
- field `onFire` : Z  =>  УДАЛЁН из Entity; одноимённые существуют в:
    - net.minecraft.client.render.entity.state.EntityRenderState : : Z
    - net.minecraft.entity.damage.DamageSources : : net.minecraft.entity.damage.DamageSource
  использование: client/render/EntityDispatcherHooks.java
- field `prevZ` : D  =>  `lastZ` : D
  использование: client/render/CameraHooks.java, client/render/DepthState.java
- field `prevPitch` : F  =>  `lastPitch` : F
  использование: client/util/EntityChecks.java
- field `prevX` : D  =>  `lastX` : D
  использование: client/render/CameraHooks.java, client/render/DepthState.java
- field `prevY` : D  =>  `lastY` : D
  использование: client/render/CameraHooks.java, client/render/DepthState.java

## LimbAnimator
- method `getPos` () -> F  =>  `getAnimationProgress` () -> F
  использование: client/util/FakePlayerCopy.java
- method `getSpeed` (F) -> F  =>  `getAmplitude` (F) -> F
  использование: client/util/FakePlayerCopy.java
- method `getPos` (F) -> F  =>  `getAnimationProgress` (F) -> F
  использование: client/util/FakePlayerCopy.java

## LivingEntity
- method `getArmorItems` () -> java.lang.Iterable  =>  УДАЛЁН из LivingEntity; одноимённые существуют в:
    - net.minecraft.server.command.SpawnArmorTrimsCommand : (net.minecraft.registry.RegistryWrapper) -> java.util.List
  использование: client/module/combat/AimAssist.java, client/module/render/PlayerESP.java, client/util/TargetSelector.java
- field `prevBodyYaw` : F  =>  `lastBodyYaw` : F
  использование: client/util/FakePlayerCopy.java
- field `prevHeadYaw` : F  =>  `lastHeadYaw` : F
  использование: client/util/FakePlayerCopy.java

## StatusEffectInstance
- method `update` (net.minecraft.entity.LivingEntity, java.lang.Runnable) -> Z  =>  `update` (net.minecraft.server.world.ServerWorld, net.minecraft.entity.LivingEntity, java.lang.Runnable) -> Z
  использование: client/module/player/ItemTracker.java, client/module/render/ResourceFinder.java

## PlayerEntity
- method `getScoreboard` () -> net.minecraft.scoreboard.Scoreboard  =>  УДАЛЁН из PlayerEntity; одноимённые существуют в:
    - net.minecraft.client.network.ClientPlayNetworkHandler : () -> net.minecraft.scoreboard.Scoreboard
    - net.minecraft.scoreboard.ScoreboardObjective : () -> net.minecraft.scoreboard.Scoreboard
    - net.minecraft.scoreboard.Team : () -> net.minecraft.scoreboard.Scoreboard
    - net.minecraft.server.MinecraftServer : () -> net.minecraft.scoreboard.ServerScoreboard
    - net.minecraft.world.World : () -> net.minecraft.scoreboard.Scoreboard
  использование: client/render/CrosshairTextures.java, client/util/HealthTracker.java
- method `requestRespawn` () -> V  =>  УДАЛЁН из PlayerEntity; одноимённые существуют в:
    - net.minecraft.client.network.ClientPlayerEntity : () -> V
  использование: client/module/player/AutoRespawn.java
- method `isCreative` () -> Z  =>  УДАЛЁН из PlayerEntity; одноимённые существуют в:
    - net.minecraft.entity.player.PlayerEntity : () -> Z
    - net.minecraft.item.tooltip.TooltipType : () -> Z
    - net.minecraft.server.network.ServerPlayerInteractionManager : () -> Z
    - net.minecraft.world.GameMode : () -> Z
  использование: client/render/CrosshairTextures.java
- method `resetLastAttackedTicks` () -> V  =>  `resetTicksSince` () -> V
  использование: client/module/combat/Hitbox.java

## PlayerInventory
- field `offHand` : net.minecraft.util.collection.DefaultedList  =>  УДАЛЁН из PlayerInventory; одноимённые существуют в:
    - net.minecraft.client.render.item.HeldItemRenderer : : net.minecraft.item.ItemStack
  использование: client/gui/hud/CooldownsHud.java, client/module/Feature.java

## ItemStack
- method `fromNbtOrEmpty` (net.minecraft.registry.RegistryWrapper$WrapperLookup, net.minecraft.nbt.NbtCompound) -> net.minecraft.item.ItemStack  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/gui/widget/ResourceFinderPanel.java
- method `fromNbt` (net.minecraft.registry.RegistryWrapper$WrapperLookup, net.minecraft.nbt.NbtElement) -> java.util.Optional  =>  УДАЛЁН из ItemStack; одноимённые существуют в:
    - net.minecraft.client.network.ServerInfo : (net.minecraft.nbt.NbtCompound) -> net.minecraft.client.network.ServerInfo
    - net.minecraft.structure.OceanRuinGenerator$Piece : (net.minecraft.structure.StructureTemplateManager, net.minecraft.nbt.NbtCompound) -> net.minecraft.structure.OceanRuinGenerator$Piece
    - net.minecraft.structure.StructurePiecesList : (net.minecraft.nbt.NbtList, net.minecraft.structure.StructureContext) -> net.minecraft.structure.StructurePiecesList
    - net.minecraft.structure.StructureStart : (net.minecraft.structure.StructureContext, net.minecraft.nbt.NbtCompound, J) -> net.minecraft.structure.StructureStart
    - net.minecraft.village.raid.RaidManager : (net.minecraft.nbt.NbtCompound) -> net.minecraft.village.raid.RaidManager
    - net.minecraft.world.chunk.SerializedChunk : (net.minecraft.world.HeightLimitView, net.minecraft.world.chunk.PalettesFactory, net.minecraft.nbt.NbtCompound) -> net.minecraft.world.chunk.SerializedChunk
    - net.minecraft.world.storage.SerializingRegionBasedStorage$LoadResult : (com.mojang.serialization.Codec, com.mojang.serialization.DynamicOps, net.minecraft.nbt.NbtElement, net.minecraft.world.storage.VersionedChunkStorage, net.minecraft.world.HeightLimitView) -> net.minecraft.world.storage.SerializingRegionBasedStorage$LoadResult
  использование: client/module/render/ShulkerPreview.java
- method `toNbtAllowEmpty` (net.minecraft.registry.RegistryWrapper$WrapperLookup) -> net.minecraft.nbt.NbtElement  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/render/ResourceFinder.java

## NbtCompound
- method `getLong` (java.lang.String) -> J  =>  `getLong` (java.lang.String) -> java.util.Optional
  использование: client/module/render/CompassCooldown.java
- method `getInt` (java.lang.String) -> I  =>  `getInt` (java.lang.String) -> java.util.Optional
  использование: client/gui/widget/ResourceFinderPanel.java
- method `getList` (java.lang.String, I) -> net.minecraft.nbt.NbtList  =>  `getList` (java.lang.String) -> java.util.Optional
  использование: client/gui/widget/ResourceFinderPanel.java, client/module/render/ShulkerPreview.java
- method `getString` (java.lang.String) -> java.lang.String  =>  `getString` (java.lang.String) -> java.util.Optional
  использование: client/gui/widget/ResourceFinderPanel.java, client/module/player/SwapWheel.java, client/module/render/CompassCooldown.java
- method `getCompound` (java.lang.String) -> net.minecraft.nbt.NbtCompound  =>  `getCompound` (java.lang.String) -> java.util.Optional
  использование: client/module/render/CompassCooldown.java, client/module/render/ShulkerPreview.java
- method `getByte` (java.lang.String) -> B  =>  `getByte` (java.lang.String) -> java.util.Optional
  использование: client/module/render/ShulkerPreview.java
- method `contains` (java.lang.String, I) -> Z  =>  УДАЛЁН из NbtCompound; одноимённые существуют в:
    - com.mojang.blaze3d.vertex.VertexFormat : (com.mojang.blaze3d.vertex.VertexFormatElement) -> Z
    - net.minecraft.client.gui.DrawContext$ScissorStack : (I, I) -> Z
    - net.minecraft.client.gui.ScreenRect : (I, I) -> Z
    - net.minecraft.client.util.math.Rect2i : (I, I) -> Z
    - net.minecraft.component.ComponentMap : (net.minecraft.component.ComponentType) -> Z
    - net.minecraft.component.ComponentHolder : (net.minecraft.component.ComponentType) -> Z
    - net.minecraft.component.type.ChargedProjectilesComponent : (net.minecraft.item.Item) -> Z
    - net.minecraft.data.tag.TagProvider$TagLookup : (net.minecraft.registry.tag.TagKey) -> Z
    - net.minecraft.entity.TypedEntityData : (java.lang.String) -> Z
  использование: client/gui/widget/ResourceFinderPanel.java, client/module/render/CompassCooldown.java, client/module/render/ShulkerPreview.java
- method `getFloat` (java.lang.String) -> F  =>  `getFloat` (java.lang.String) -> java.util.Optional
  использование: client/gui/widget/ResourceFinderPanel.java

## NbtList
- method `getCompound` (I) -> net.minecraft.nbt.NbtCompound  =>  `getCompound` (I) -> java.util.Optional
  использование: client/module/render/ShulkerPreview.java
- method `getList` (I) -> net.minecraft.nbt.NbtList  =>  `getList` (I) -> java.util.Optional
  использование: client/module/render/ShulkerPreview.java
- field `type` : B  =>  УДАЛЁН из NbtList; одноимённые существуют в:
    - net.minecraft.block.AbstractSignBlock : : net.minecraft.block.WoodType
    - net.minecraft.block.AbstractSkullBlock : : net.minecraft.block.SkullBlock$SkullType
    - net.minecraft.block.FenceGateBlock : : net.minecraft.block.WoodType
    - net.minecraft.block.entity.BlockEntity : : net.minecraft.block.entity.BlockEntityType
    - net.minecraft.block.enums.NoteBlockInstrument : : net.minecraft.block.enums.NoteBlockInstrument$Type
    - net.minecraft.client.gl.GlDebug$DebugMessage : : I
    - net.minecraft.client.gui.hud.debug.DebugHudProfile : : net.minecraft.client.gui.hud.debug.DebugProfileType
    - net.minecraft.client.gui.screen.advancement.AdvancementTab : : net.minecraft.client.gui.screen.advancement.AdvancementTabType
    - net.minecraft.client.realms.dto.RealmsNotification : : java.lang.String
  использование: client/module/render/ShulkerPreview.java

## StringNbtReader
- method `parse` (java.lang.String) -> net.minecraft.nbt.NbtCompound  =>  УДАЛЁН из StringNbtReader; одноимённые существуют в:
    - net.minecraft.client.gui.screen.ingame.TestInstanceBlockScreen : (java.lang.String) -> I
    - net.minecraft.client.network.ServerAddress : (java.lang.String) -> net.minecraft.client.network.ServerAddress
    - net.minecraft.client.realms.dto.Backup : (com.google.gson.JsonElement) -> net.minecraft.client.realms.dto.Backup
    - net.minecraft.client.realms.dto.BackupList : (java.lang.String) -> net.minecraft.client.realms.dto.BackupList
    - net.minecraft.client.realms.dto.Ops : (java.lang.String) -> net.minecraft.client.realms.dto.Ops
    - net.minecraft.client.realms.dto.PendingInvite : (com.google.gson.JsonObject) -> net.minecraft.client.realms.dto.PendingInvite
    - net.minecraft.client.realms.dto.PendingInvitesList : (java.lang.String) -> net.minecraft.client.realms.dto.PendingInvitesList
    - net.minecraft.client.realms.dto.RealmsNews : (java.lang.String) -> net.minecraft.client.realms.dto.RealmsNews
    - net.minecraft.client.realms.dto.RealmsNotification : (java.lang.String) -> java.util.List
  использование: client/data/SwapWheelData.java, client/gui/widget/ResourceFinderPanel.java

## ClientConnection
- method `send` (net.minecraft.network.packet.Packet, net.minecraft.network.PacketCallbacks) -> V  =>  `send` (net.minecraft.network.packet.Packet, io.netty.channel.ChannelFutureListener) -> V
  использование: client/module/player/RPSpoofer.java
- method `send` (net.minecraft.network.packet.Packet, net.minecraft.network.PacketCallbacks, Z) -> V  =>  `send` (net.minecraft.network.packet.Packet, io.netty.channel.ChannelFutureListener, Z) -> V
  использование: client/module/player/RPSpoofer.java

## ClickSlotC2SPacket
- method `getStack` () -> net.minecraft.item.ItemStack  =>  УДАЛЁН из ClickSlotC2SPacket; одноимённые существуют в:
    - net.minecraft.entity.FlyingItemEntity : () -> net.minecraft.item.ItemStack
    - net.minecraft.entity.ItemEntity : () -> net.minecraft.item.ItemStack
    - net.minecraft.inventory.Inventory : (I) -> net.minecraft.item.ItemStack
    - net.minecraft.inventory.SingleStackInventory : () -> net.minecraft.item.ItemStack
    - net.minecraft.item.ItemUsageContext : () -> net.minecraft.item.ItemStack
    - net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket : () -> net.minecraft.item.ItemStack
    - net.minecraft.screen.slot.Slot : () -> net.minecraft.item.ItemStack
  использование: client/module/movement/InvMove.java
- method `getSlot` () -> I  =>  УДАЛЁН из ClickSlotC2SPacket; одноимённые существуют в:
    - net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket : () -> net.minecraft.scoreboard.ScoreboardDisplaySlot
    - net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket : () -> I
    - net.minecraft.screen.ScreenHandler : (I) -> net.minecraft.screen.slot.Slot
  использование: client/module/movement/InvMove.java
- method `getSyncId` () -> I  =>  УДАЛЁН из ClickSlotC2SPacket; одноимённые существуют в:
    - net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket : () -> I
    - net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket : () -> I
    - net.minecraft.network.packet.s2c.play.OpenMountScreenS2CPacket : () -> I
    - net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket : () -> I
    - net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket : () -> I
    - net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket : () -> I
    - net.minecraft.network.packet.s2c.play.SetTradeOffersS2CPacket : () -> I
  использование: client/module/movement/InvMove.java
- method `getActionType` () -> net.minecraft.screen.slot.SlotActionType  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/module/movement/InvMove.java
- field `slot` : I  =>  УДАЛЁН из ClickSlotC2SPacket; одноимённые существуют в:
    - net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen$CreativeSlot : : net.minecraft.screen.slot.Slot
    - net.minecraft.client.realms.gui.screen.RealmsCreateWorldScreen : : I
    - net.minecraft.client.realms.gui.screen.RealmsSlotOptionsScreen : : net.minecraft.client.realms.dto.RealmsSlot
    - net.minecraft.client.realms.task.DownloadTask : : I
    - net.minecraft.client.realms.task.SwitchSlotTask : : I
    - net.minecraft.component.type.EquippableComponent$Builder : : net.minecraft.entity.EquipmentSlot
    - net.minecraft.enchantment.EnchantmentEffectContext : : net.minecraft.entity.EquipmentSlot
    - net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket : : S
    - net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket : : S
  использование: client/module/movement/InvMove.java
- field `syncId` : I  =>  УДАЛЁН из ClickSlotC2SPacket; одноимённые существуют в:
    - net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket : : I
    - net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket : : I
    - net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket : : I
    - net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket : : I
    - net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket : : I
    - net.minecraft.network.packet.s2c.play.CraftFailedResponseS2CPacket : : I
    - net.minecraft.network.packet.s2c.play.InventoryS2CPacket : : I
    - net.minecraft.network.packet.s2c.play.OpenMountScreenS2CPacket : : I
    - net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket : : I
  использование: client/module/movement/InvMove.java

## Style
- field `font` : net.minecraft.util.Identifier  =>  `font` : net.minecraft.text.StyleSpriteSource
  использование: client/render/NameTagRenderer.java

## Direction
- method `getId` () -> I  =>  `getIndex` () -> I
  использование: client/module/render/ResourceFinder.java
- method `getName` () -> java.lang.String  =>  `getId` () -> java.lang.String
  использование: client/module/render/ResourceFinder.java
- method `transform` (org.joml.Matrix4f, net.minecraft.util.math.Direction) -> net.minecraft.util.math.Direction  =>  `transform` (org.joml.Matrix4fc, net.minecraft.util.math.Direction) -> net.minecraft.util.math.Direction
  использование: client/render/CameraHooks.java

## Direction$Axis
- method `getName` () -> java.lang.String  =>  `getId` () -> java.lang.String
  использование: client/module/render/ResourceFinder.java

## MathHelper
- method `cos` (F) -> F  =>  `cos` (D) -> F
  использование: client/module/combat/AimAssist.java, client/module/combat/Hitbox.java, client/module/movement/BoatFly.java, client/module/render/ItemRadius.java, client/module/render/Tracers.java, client/module/render/Trajectories.java ...
- method `sin` (F) -> F  =>  `sin` (D) -> F
  использование: client/module/combat/AimAssist.java, client/module/combat/Hitbox.java, client/module/movement/BoatFly.java, client/module/render/ItemRadius.java, client/module/render/Tracers.java, client/module/render/Trajectories.java ...

## GameMode
- method `getId` () -> I  =>  `getIndex` () -> I
  использование: client/render/TabListHooks.java
- method `getName` () -> java.lang.String  =>  `getId` () -> java.lang.String
  использование: client/gui/hud/StaffHud.java, client/render/TabListHooks.java
- field `name` : java.lang.String  =>  `id` : java.lang.String
  использование: client/render/TabListHooks.java

## World
- method `disconnect` () -> V  =>  УДАЛЁН из World; одноимённые существуют в:
    - net.minecraft.client.MinecraftClient : (net.minecraft.client.gui.screen.Screen, Z, Z) -> V
    - net.minecraft.client.gui.screen.dialog.DialogNetworkAccess : (net.minecraft.text.Text) -> V
    - net.minecraft.client.world.ClientWorld : (net.minecraft.text.Text) -> V
    - net.minecraft.network.ClientConnection : (net.minecraft.text.Text) -> V
    - net.minecraft.server.network.ServerCommonNetworkHandler : (net.minecraft.text.Text) -> V
    - net.minecraft.server.network.ServerLoginNetworkHandler : (net.minecraft.text.Text) -> V
  использование: client/module/player/AutoLeave.java
- field `border` : net.minecraft.world.border.WorldBorder  =>  УДАЛЁН ПОЛНОСТЬЮ (заместителя по имени нет)
  использование: client/render/WorldRenderHooks.java