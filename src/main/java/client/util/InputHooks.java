package client.util;

import client.api.Hook;
import client.api.HookClass;
import client.enums.InjectPoint;
import client.gui.widget.UiContext;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ChatScreen;

@HookClass(ChatScreen.class)
public class InputHooks {
   @Hook(
      target = Element.class,
      method = "method_25402",
      desc = "(Lnet/minecraft/class_11909;Z)Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isChatScreenMouseInputBoolean(Element element, net.minecraft.client.input.MouseInput mouseInput, boolean flag) {
      if (!(element instanceof ChatScreen)) {
         return true;
      } else {
         MinecraftClient minecraftclient = MinecraftClient.getInstance();
         double d0 = minecraftclient != null && minecraftclient.mouse != null ? minecraftclient.mouse.getX() : 0.0;
         double d1 = minecraftclient != null && minecraftclient.mouse != null ? minecraftclient.mouse.getY() : 0.0;
         int i = mouseInput != null ? mouseInput.getKeycode() : 0;
         return i != 0 ? true : !CoordsParser.isDoubleDouble(d0, d1);
      }
   }

   @Hook(
      target = Element.class,
      method = "method_25401",
      desc = "(DDDD)Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isChatScreenDoubleDoubleDoubleDouble(Element element, double value, double value2, double value3, double value4) {
      if (!(element instanceof ChatScreen)) {
         return true;
      } else {
         return !UiContext.getInstance().isDoubleDoubleDouble(value2, value4, value);
      }
   }

   @Hook(
      target = Keyboard.class,
      method = "method_1457",
      desc = "(JLnet/minecraft/class_11905;)V",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isKeyboardLongCharInput(Keyboard keyboard, long time, net.minecraft.client.input.CharInput charInput) {
      MinecraftClient minecraftclient = MinecraftClient.getInstance();
      if (minecraftclient != null && minecraftclient.currentScreen instanceof ChatScreen && charInput != null && charInput.isValidChar()) {
         String s = charInput.asString();
         if (s != null && !s.isEmpty()) {
            if (s.length() == 1) {
               return !UiContext.getInstance().isCharInt(s.charAt(0), 0);
            } else {
               boolean flag = UiContext.getInstance().isCharInt(Character.highSurrogate(s.charAt(0)), 0);
               boolean flag1 = UiContext.getInstance().isCharInt(Character.lowSurrogate(s.charAt(s.length() - 1)), 0);
               return !flag && !flag1;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   @Hook(
      target = Element.class,
      method = "method_25404",
      desc = "(Lnet/minecraft/class_11908;)Z",
      getInjectPoint = InjectPoint.CANCELLABLE
   )
   public static boolean isChatScreenKeyInput(Element element, net.minecraft.client.input.KeyInput keyInput) {
      if (!(element instanceof ChatScreen) || keyInput == null) {
         return true;
      } else {
         // 1.21.11: keyPressed takes a KeyInput record (keycode + modifiers); the old
         // scancode slot had no equivalent and is passed as 0.
         return !UiContext.getInstance().isIntIntInt2(keyInput.getKeycode(), 0, keyInput.modifiers());
      }
   }
}
