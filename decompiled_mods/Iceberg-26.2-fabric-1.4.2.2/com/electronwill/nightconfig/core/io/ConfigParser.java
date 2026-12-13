package com.electronwill.nightconfig.core.io;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.utils.FastStringReader;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public interface ConfigParser<C extends Config> {
   ConfigFormat<C> getFormat();

   C parse(Reader var1);

   void parse(Reader var1, Config var2, ParsingMode var3);

   default C parse(String input) {
      return this.parse(new FastStringReader(input));
   }

   default void parse(String input, Config destination, ParsingMode parsingMode) {
      this.parse(new StringReader(input), destination, parsingMode);
   }

   default C parse(InputStream input) {
      return this.parse(input, StandardCharsets.UTF_8);
   }

   default C parse(InputStream input, Charset charset) {
      return this.parse(new BufferedReader(new InputStreamReader(input, charset)));
   }

   default void parse(InputStream input, Config destination, ParsingMode parsingMode) {
      this.parse(input, destination, parsingMode, StandardCharsets.UTF_8);
   }

   default void parse(InputStream input, Config destination, ParsingMode parsingMode, Charset charset) {
      Reader reader = new BufferedReader(new InputStreamReader(input, charset));
      this.parse(reader, destination, parsingMode);
   }

   default C parse(File file, FileNotFoundAction nefAction) {
      return this.parse(file, nefAction, StandardCharsets.UTF_8);
   }

   default C parse(File file, FileNotFoundAction nefAction, Charset charset) {
      return this.parse(file.toPath(), nefAction, charset);
   }

   default void parse(File file, Config destination, ParsingMode parsingMode, FileNotFoundAction nefAction) {
      this.parse(file, destination, parsingMode, nefAction, StandardCharsets.UTF_8);
   }

   default void parse(File file, Config destination, ParsingMode parsingMode, FileNotFoundAction nefAction, Charset charset) {
      this.parse(file.toPath(), destination, parsingMode, nefAction, charset);
   }

   default C parse(Path file, FileNotFoundAction nefAction) {
      return this.parse(file, nefAction, StandardCharsets.UTF_8);
   }

   default C parse(Path file, FileNotFoundAction nefAction, Charset charset) {
      try {
         if (Files.notExists(file) && !nefAction.run(file, this.getFormat())) {
            return this.getFormat().createConfig();
         }

         try (InputStream input = Files.newInputStream(file)) {
            return this.parse(input, charset);
         }
      } catch (IOException e) {
         throw new WritingException("An I/O error occured", e);
      }
   }

   default void parse(Path file, Config destination, ParsingMode parsingMode, FileNotFoundAction nefAction) {
      this.parse(file, destination, parsingMode, nefAction, StandardCharsets.UTF_8);
   }

   default void parse(Path file, Config destination, ParsingMode parsingMode, FileNotFoundAction nefAction, Charset charset) {
      try {
         if (!Files.notExists(file) || nefAction.run(file, this.getFormat())) {
            try (InputStream input = Files.newInputStream(file)) {
               this.parse(input, destination, parsingMode, charset);
            }
         }
      } catch (IOException e) {
         throw new WritingException("An I/O error occured", e);
      }
   }

   default C parse(URL url) {
      URLConnection connection;
      try {
         connection = url.openConnection();
      } catch (IOException e) {
         throw new WritingException("Unable to connect to the URL", e);
      }

      String encoding = connection.getContentEncoding();
      Charset charset = encoding == null ? StandardCharsets.UTF_8 : Charset.forName(encoding);

      try (Reader reader = new BufferedReader(new InputStreamReader(url.openStream(), charset))) {
         return this.parse(reader);
      } catch (IOException e) {
         throw new WritingException("An I/O error occured", e);
      }
   }

   default void parse(URL url, Config destination, ParsingMode parsingMode) {
      URLConnection connection;
      try {
         connection = url.openConnection();
      } catch (IOException e) {
         throw new WritingException("Unable to connect to the URL", e);
      }

      String encoding = connection.getContentEncoding();
      Charset charset = encoding == null ? StandardCharsets.UTF_8 : Charset.forName(encoding);

      try (Reader reader = new BufferedReader(new InputStreamReader(url.openStream(), charset))) {
         this.parse(reader, destination, parsingMode);
      } catch (IOException e) {
         throw new WritingException("An I/O error occured", e);
      }
   }
}
