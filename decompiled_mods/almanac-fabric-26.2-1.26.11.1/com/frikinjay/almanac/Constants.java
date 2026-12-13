package com.frikinjay.almanac;

import com.frikinjay.almanac.config.ConfigEntry;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
   public static final String MOD_ID = "almanac";
   public static final String MOD_NAME = "Almanac";
   public static final Logger LOG = LoggerFactory.getLogger("Almanac");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public static final List<Consumer<CommandDispatcher<CommandSourceStack>>> COMMAND_REGISTRATIONS = new CopyOnWriteArrayList<>();
   public static final Map<String, ConfigEntry<?>> CONFIG_ENTRIES = new ConcurrentHashMap<>();
   @Deprecated
   public static final SimpleDateFormat BACKUP_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
}
