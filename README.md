# Source installation information for modders

This code follows the Minecraft Forge installation methodology. It will apply
some small patches to the vanilla MCP source code, giving you and it access
to some of the data and functions you need to build a successful mod.

Note also that the patches are built against "un-renamed" MCP source code (aka
SRG Names) - this means that you will not be able to read them directly against
normal code.

## Setup Process

**Step 1:** Open your command-line and browse to the folder where you extracted the zip file.

**Step 2:** You're left with a choice.

If you prefer to use **Eclipse**:
1. Run the following command: `./gradlew genEclipseRuns`
2. Open Eclipse, Import > Existing Gradle Project > Select Folder
   or run `gradlew eclipse` to generate the project.

If you prefer to use **IntelliJ**:
1. Open IDEA, and import project.
2. Select your build.gradle file and have it import.
3. Run the following command: `./gradlew genIntellijRuns`
4. Refresh the Gradle Project in IDEA if required.

If at any point you are missing libraries in your IDE, or you've run into problems you can
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything
(this does not affect your code) and then start the process again.

## Mapping Names

By default, the MDK is configured to use the official mapping names from Mojang for methods and fields
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license, if you do not agree with it you can change your mapping names to other crowdsourced names in your
build.gradle. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/MinecraftForge/MCPConfig/blob/master/Mojang.md

## Additional Resources

- Community Documentation: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/
- LexManos' Install Video: https://youtu.be/8VEdtQLuLO0
- Forge Forums: https://forums.minecraftforge.net/
- Forge Discord: https://discord.minecraftforge.net/

---

## License / 授权说明

本模组采用 **代码与资源分离授权** 的方式，具体规则如下：

### 1. 代码授权 (Code License)
本模组的所有 Java 源代码基于 **[LGPL-2.1 / MIT / 你的代码协议]** 协议开源（请查阅根目录下的 `LICENSE-CODE` 文件）。你可以自由地参考、修改或分发本模组的代码，但必须保留原作者的版权声明。

### 2. 资源授权 (Assets License)
本模组的**所有美术资源、音效、模型和本地化文件**（包括但不限于 `src/main/resources/assets/hollow/` 下的所有内容）保留所有权利 (**All Rights Reserved**)。未经作者书面许可，**严禁**提取、修改、二次分发或将其用于其他项目（请查阅根目录下的 `LICENSE-ASSETS` 文件）。