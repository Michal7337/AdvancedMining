package win.codingboulder.advancedmining;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import win.codingboulder.advancedmining.mechanics.BlockDrops;
import win.codingboulder.advancedmining.mechanics.DefaultBlocks;
import win.codingboulder.advancedmining.mechanics.DefaultTools;
import win.codingboulder.advancedmining.util.BlockDropsArgument;
import win.codingboulder.advancedmining.util.CustomBlockArgument;

import java.util.ArrayList;
import java.util.List;

import static io.papermc.paper.command.brigadier.Commands.literal;
import static io.papermc.paper.command.brigadier.Commands.argument;

@SuppressWarnings("UnstableApiUsage")
public class AdvancedMiningCommand {

    public AdvancedMiningCommand(@NotNull JavaPlugin plugin) {

        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(

            literal("advmining")
                .requires(source -> source.getSender().hasPermission("advancedmining.command.admin"))

                .then(literal("block")

                    .then(literal("create")
                        .then(argument("id", StringArgumentType.word())
                            .then(argument("name", StringArgumentType.string())
                                .then(argument("material", ArgumentTypes.blockState())
                                    .then(argument("strength", FloatArgumentType.floatArg(-1))
                                        .then(argument("hardness", IntegerArgumentType.integer(0))
                                            .executes(context -> {

                                                Material mat = context.getArgument("material", BlockState.class).getType();
                                                if (mat.isAir()) {
                                                    context.getSource().getSender().sendRichMessage("<red>Block material cannot be air!");
                                                    return 1;
                                                }

                                                CustomBlock customBlock = new CustomBlock(
                                                    StringArgumentType.getString(context, "id"),
                                                    StringArgumentType.getString(context, "name"),
                                                    mat,
                                                    FloatArgumentType.getFloat(context, "strength"),
                                                    IntegerArgumentType.getInteger(context, "hardness"),
                                                    "",
                                                    "",
                                                    "",
                                                    "",
                                                    mat,
                                                    ""
                                                );

                                                customBlock.saveToFile();
                                                CustomBlock.loadedBlocks().put(customBlock.id(), customBlock);

                                                context.getSource().getSender().sendRichMessage("<green>Block created!");

                                                return 1;

                                            })

                                            .then(argument("best-tool", StringArgumentType.word())

                                                .executes(context -> {

                                                    Material mat = context.getArgument("material", BlockState.class).getType();
                                                    if (mat.isAir()) {
                                                        context.getSource().getSender().sendRichMessage("<red>Block material cannot be air!");
                                                        return 1;
                                                    }

                                                    CustomBlock customBlock = new CustomBlock(
                                                        StringArgumentType.getString(context, "id"),
                                                        StringArgumentType.getString(context, "name"),
                                                        mat,
                                                        FloatArgumentType.getFloat(context, "strength"),
                                                        IntegerArgumentType.getInteger(context, "hardness"),
                                                        StringArgumentType.getString(context, "best-tool"),
                                                        "",
                                                        "",
                                                        "",
                                                        mat,
                                                        ""
                                                    );

                                                    customBlock.saveToFile();
                                                    CustomBlock.loadedBlocks().put(customBlock.id(), customBlock);

                                                    return 1;

                                                })

                                                .then(argument("texture", StringArgumentType.string())
                                                    .then(argument("break-sound", ArgumentTypes.resourceKey(RegistryKey.SOUND_EVENT))
                                                        .then(argument("place-sound", ArgumentTypes.resourceKey(RegistryKey.SOUND_EVENT))
                                                            .then(argument("icon-material", ArgumentTypes.blockState())
                                                                .then(argument("drops-file", StringArgumentType.word())
                                                                    .executes(context -> {

                                                                        Material mat = context.getArgument("material", BlockState.class).getType();
                                                                        if (mat.isAir()) {
                                                                            context.getSource().getSender().sendRichMessage("<red>Block material cannot be air!");
                                                                            return 1;
                                                                        }

                                                                        CustomBlock customBlock = new CustomBlock(
                                                                            StringArgumentType.getString(context, "id"),
                                                                            StringArgumentType.getString(context, "name"),
                                                                            mat,
                                                                            FloatArgumentType.getFloat(context, "strength"),
                                                                            IntegerArgumentType.getInteger(context, "hardness"),
                                                                            StringArgumentType.getString(context, "best-tool"),
                                                                            StringArgumentType.getString(context, "texture"),
                                                                            context.getArgument("break-sound", TypedKey.class).asString(),
                                                                            context.getArgument("place-sound", TypedKey.class).asString(),
                                                                            context.getArgument("icon-material", BlockState.class).getType(),
                                                                            StringArgumentType.getString(context, "drops-file")
                                                                        );

                                                                        customBlock.saveToFile();
                                                                        CustomBlock.loadedBlocks().put(customBlock.id(), customBlock);

                                                                        context.getSource().getSender().sendRichMessage("<green>Block created!");

                                                                        return 1;

                                                                    }))))))
                                            )

                                        )))))
                    )

                    .then(literal("edit")
                        .then(argument("block", CustomBlockArgument.blockArgument())

                            .then(literal("drops-file")
                                .then(argument("file", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        BlockDrops.loadedDrops().keySet().forEach(builder::suggest);
                                        return builder.buildFuture();
                                    })
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setDropsFile(context.getArgument("file", String.class)));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                                .then(literal("unbind-drops-file")
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setDropsFile(""));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("best-tool")
                                .then(argument("tool", StringArgumentType.word())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setBestTool(context.getArgument("tool", String.class)));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("texture")
                                .then(argument("texture", ArgumentTypes.key())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setTexture(context.getArgument("texture", Key.class)));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("icon-material")
                                .then(argument("material", ArgumentTypes.blockState())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setIconMaterial(context.getArgument("material", BlockState.class).getType()));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("break-sound")
                                .then(argument("sound", ArgumentTypes.resourceKey(RegistryKey.SOUND_EVENT))
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setBreakSound(context.getArgument("sound", TypedKey.class)));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("place-sound")
                                .then(argument("sound", ArgumentTypes.resourceKey(RegistryKey.SOUND_EVENT))
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setPlaceSound(context.getArgument("sound", TypedKey.class)));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )

                            .then(literal("add-drop-itself")
                                .executes(context -> {

                                    CustomBlock customBlock = context.getArgument("block", CustomBlock.class);

                                    ItemStack item = ItemStack.of(customBlock.iconMaterial());
                                    item.setData(DataComponentTypes.ITEM_NAME, customBlock.name());
                                    if (customBlock.texture() != null) item.setData(DataComponentTypes.ITEM_MODEL, customBlock.texture());
                                    item.editPersistentDataContainer(pdc -> pdc.set(AdvancedMining.PLACED_BLOCK_KEY, PersistentDataType.STRING, customBlock.id()));

                                    String dropsFile = customBlock.rawDropsFile();
                                    if (dropsFile == null || dropsFile.isEmpty()) {

                                        BlockDrops blockDrops = new BlockDrops(customBlock.id());
                                        blockDrops.entries().add(new BlockDrops.Entry("itself", item, 1, 1, 1));
                                        BlockDrops.loadedDrops().put(customBlock.id(), blockDrops);
                                        blockDrops.saveToFile();
                                        customBlock.setDropsFile(customBlock.id());
                                        customBlock.saveToFile();
                                        blockDrops.loadDropsMap();

                                    } else {

                                        BlockDrops blockDrops = BlockDrops.loadedDrops().get(dropsFile);
                                        if (blockDrops == null) {

                                            BlockDrops newDrops = new BlockDrops(customBlock.rawDropsFile());
                                            newDrops.entries().add(new BlockDrops.Entry("itself", item, 1, 1, 1));
                                            BlockDrops.loadedDrops().put(customBlock.id(), newDrops);
                                            newDrops.saveToFile();
                                            newDrops.loadDropsMap();

                                        } else {

                                            blockDrops.entries().add(new BlockDrops.Entry("itself", item, 1, 1, 1));
                                            blockDrops.saveToFile();
                                            blockDrops.loadDropsMap();

                                        }

                                    }

                                    context.getSource().getSender().sendRichMessage("<green>Drop added!");
                                    return 1;

                                })
                            )
                            .then(literal("material")
                                .then(argument("material", ArgumentTypes.blockState())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setMaterial(context.getArgument("material", BlockState.class).getType()));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )
                            .then(literal("name")
                                .then(argument("new-name", StringArgumentType.string())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setName(StringArgumentType.getString(context, "new-name")));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )
                            .then(literal("strength")
                                .then(argument("strength", IntegerArgumentType.integer(-1))
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setStrength(IntegerArgumentType.getInteger(context, "strength")));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )
                            .then(literal("hardness")
                                .then(argument("hardness", IntegerArgumentType.integer(0))
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setHardness(IntegerArgumentType.getInteger(context, "hardness")));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )
                            .then(literal("requires-can-break")
                                .then(argument("value", BoolArgumentType.bool())
                                    .executes(context -> {

                                        CustomBlock block = context.getArgument("block", CustomBlock.class);
                                        block.editAndSave(b -> b.setRequiresCanBreak(BoolArgumentType.getBool(context, "value")));

                                        context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                        return 1;

                                    }))
                            )
                            .then(literal("dropped-xp")
                                .then(argument("min-amount", IntegerArgumentType.integer(0))
                                    .then(argument("max-amount", IntegerArgumentType.integer(0))
                                        .executes(context -> {

                                            CustomBlock block = context.getArgument("block", CustomBlock.class);
                                            block.editAndSave(b -> {
                                                b.setMinXpDrop(IntegerArgumentType.getInteger(context, "min-amount"));
                                                b.setMaxXpDrop(IntegerArgumentType.getInteger(context, "max-amount"));
                                            });

                                            context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                            return 1;

                                        })))
                            )
                            .then(literal("mining-spread")
                                .then(literal("enable-mining-spread")
                                    .then(argument("enable", BoolArgumentType.bool())
                                        .executes(context -> {

                                            CustomBlock block = context.getArgument("block", CustomBlock.class);
                                            block.editAndSave(b -> b.setEnableMiningSpread(BoolArgumentType.getBool(context, "enable")));

                                            context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                            return 1;

                                        }))
                                )
                                .then(literal("spread-resistance")
                                    .then(argument("resistance", FloatArgumentType.floatArg(0.000000000001f))
                                        .executes(context -> {

                                            CustomBlock block = context.getArgument("block", CustomBlock.class);
                                            block.editAndSave(b -> b.setMiningSpreadResistance(FloatArgumentType.getFloat(context, "resistance")));

                                            context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                            return 1;

                                        }))
                                )
                                .then(literal("spread-compatible-blocks")
                                    .then(literal("add-block")
                                        .then(argument("block-id", CustomBlockArgument.blockArgument())
                                            .executes(context -> {

                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                block.editAndSave(b -> b.miningSpreadCompatibleBlocks().add(context.getArgument("block-id", CustomBlock.class).id()));

                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                return 1;

                                            }))
                                    )
                                    .then(literal("remove-block")
                                        .then(argument("block-id", StringArgumentType.word())
                                            .suggests((context, builder) -> {
                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                block.miningSpreadCompatibleBlocks().forEach(builder::suggest);
                                                return builder.buildFuture();
                                            })
                                            .executes(context -> {

                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                block.editAndSave(b -> b.miningSpreadCompatibleBlocks().remove(context.getArgument("block-id", CustomBlock.class).id()));

                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                return 1;

                                            }))
                                    )
                                )
                            )
                            .then(literal("regeneration")
                                .then(literal("set-primary-regen")
                                    .then(literal("no-regen")
                                        .executes(context -> {

                                            CustomBlock block = context.getArgument("block", CustomBlock.class);
                                            block.editAndSave(customBlock -> customBlock.setBlockRegenType(null));

                                            context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                            return 1;

                                        })
                                    )
                                    .then(literal("regen-vanilla")
                                        .then(argument("resulting-material", ArgumentTypes.blockState())
                                            .then(argument("regen-time", IntegerArgumentType.integer(-1))
                                                .then(argument("regen-delay", IntegerArgumentType.integer(0))

                                                    .then(literal("temporary-block-vanilla")
                                                        .then(argument("temporary-material", ArgumentTypes.blockState())
                                                            .executes(context -> {

                                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                block.editAndSave(customBlock -> {

                                                                    customBlock.setBlockRegenType("vanilla");
                                                                    customBlock.setRegenVanillaMaterial(context.getArgument("resulting-material", BlockState.class).getType());

                                                                    customBlock.setRegenTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                    customBlock.setRegenDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                    customBlock.setRegenTempBlockType("vanilla");
                                                                    customBlock.setRegenTempVanillaMaterial(context.getArgument("temporary-material", BlockState.class).getType());

                                                                });

                                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                return 1;

                                                            }))
                                                    )
                                                    .then(literal("temporary-block-custom")
                                                        .then(argument("temporary-custom-block", CustomBlockArgument.blockArgument())
                                                            .executes(context -> {

                                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                block.editAndSave(customBlock -> {

                                                                    customBlock.setBlockRegenType("vanilla");
                                                                    customBlock.setRegenVanillaMaterial(context.getArgument("resulting-material", BlockState.class).getType());

                                                                    customBlock.setRegenTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                    customBlock.setRegenDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                    customBlock.setRegenTempBlockType("custom");
                                                                    customBlock.setRegenTempCustomBlock(context.getArgument("temporary-custom-block", CustomBlock.class).id());

                                                                });

                                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                return 1;

                                                            }))
                                                    ))))
                                    )
                                    .then(literal("regen-custom")
                                        .then(argument("resulting-custom-block", CustomBlockArgument.blockArgument())
                                            .then(argument("regen-time", IntegerArgumentType.integer(-1))
                                                .then(argument("regen-delay", IntegerArgumentType.integer(0))

                                                    .then(literal("temporary-block-vanilla")
                                                        .then(argument("temporary-material", ArgumentTypes.blockState())
                                                            .executes(context -> {

                                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                block.editAndSave(customBlock -> {

                                                                    customBlock.setBlockRegenType("custom");
                                                                    customBlock.setRegenCustomBlock(context.getArgument("resulting-custom-block", CustomBlock.class).id());

                                                                    customBlock.setRegenTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                    customBlock.setRegenDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                    customBlock.setRegenTempBlockType("vanilla");
                                                                    customBlock.setRegenTempVanillaMaterial(context.getArgument("temporary-material", BlockState.class).getType());

                                                                });

                                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                return 1;

                                                            }))
                                                    )
                                                    .then(literal("temporary-block-custom")
                                                        .then(argument("temporary-custom-block", CustomBlockArgument.blockArgument())
                                                            .executes(context -> {

                                                                CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                block.editAndSave(customBlock -> {

                                                                    customBlock.setBlockRegenType("custom");
                                                                    customBlock.setRegenCustomBlock(context.getArgument("resulting-custom-block", CustomBlock.class).id());

                                                                    customBlock.setRegenTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                    customBlock.setRegenDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                    customBlock.setRegenTempBlockType("custom");
                                                                    customBlock.setRegenTempCustomBlock(context.getArgument("temporary-custom-block", CustomBlock.class).id());

                                                                });

                                                                context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                return 1;

                                                            })
                                                        )
                                                    )))))
                                )
                                .then(literal("set-alternate-regen")
                                    .then(literal("no-regen")
                                        .executes(context -> {

                                            CustomBlock block = context.getArgument("block", CustomBlock.class);
                                            block.editAndSave(customBlock -> customBlock.setRegenAlternativeType(null));

                                            context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                            return 1;

                                        })
                                    )
                                    .then(literal("regen-vanilla")
                                        .then(argument("chance", FloatArgumentType.floatArg(0, 1))
                                            .then(argument("resulting-material", ArgumentTypes.blockState())
                                                .then(argument("regen-time", IntegerArgumentType.integer(-1))
                                                    .then(argument("regen-delay", IntegerArgumentType.integer(0))

                                                        .then(literal("temporary-block-vanilla")
                                                            .then(argument("temporary-material", ArgumentTypes.blockState())
                                                                .executes(context -> {

                                                                    CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                    block.editAndSave(customBlock -> {

                                                                        customBlock.setRegenAlternativeType("vanilla");
                                                                        customBlock.setRegenAltVanillaMaterial(context.getArgument("resulting-material", BlockState.class).getType());

                                                                        customBlock.setRegenAlternativeChance(FloatArgumentType.getFloat(context, "chance"));
                                                                        customBlock.setRegenAlternativeTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                        customBlock.setRegenAlternativeDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                        customBlock.setRegenTempBlockType("vanilla");
                                                                        customBlock.setRegenTempVanillaMaterial(context.getArgument("temporary-material", BlockState.class).getType());

                                                                    });

                                                                    context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                    return 1;

                                                                }))
                                                        )
                                                        .then(literal("temporary-block-custom")
                                                            .then(argument("temporary-custom-block", CustomBlockArgument.blockArgument())
                                                                .executes(context -> {

                                                                    CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                    block.editAndSave(customBlock -> {

                                                                        customBlock.setRegenAlternativeType("vanilla");
                                                                        customBlock.setRegenAltVanillaMaterial(context.getArgument("resulting-material", BlockState.class).getType());

                                                                        customBlock.setRegenAlternativeChance(FloatArgumentType.getFloat(context, "chance"));
                                                                        customBlock.setRegenAlternativeTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                        customBlock.setRegenAlternativeDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                        customBlock.setRegenTempBlockType("custom");
                                                                        customBlock.setRegenTempCustomBlock(context.getArgument("temporary-custom-block", CustomBlock.class).id());

                                                                    });

                                                                    context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                    return 1;

                                                                }))
                                                        )))))
                                        )

                                    .then(literal("regen-custom")
                                        .then(argument("chance", FloatArgumentType.floatArg(0, 1))
                                            .then(argument("resulting-custom-block", CustomBlockArgument.blockArgument())
                                                .then(argument("regen-time", IntegerArgumentType.integer(-1))
                                                    .then(argument("regen-delay", IntegerArgumentType.integer(0))

                                                        .then(literal("temporary-block-vanilla")
                                                            .then(argument("temporary-material", ArgumentTypes.blockState())
                                                                .executes(context -> {

                                                                    CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                    block.editAndSave(customBlock -> {

                                                                        customBlock.setRegenAlternativeType("custom");
                                                                        customBlock.setRegenAltCustomBlock(context.getArgument("resulting-custom-block", CustomBlock.class).id());

                                                                        customBlock.setRegenAlternativeChance(FloatArgumentType.getFloat(context, "chance"));
                                                                        customBlock.setRegenAlternativeTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                        customBlock.setRegenAlternativeDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                        customBlock.setRegenTempBlockType("vanilla");
                                                                        customBlock.setRegenTempVanillaMaterial(context.getArgument("temporary-material", BlockState.class).getType());

                                                                    });

                                                                    context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                    return 1;

                                                                }))
                                                        )
                                                        .then(literal("temporary-block-custom")
                                                            .then(argument("temporary-custom-block", CustomBlockArgument.blockArgument())
                                                                .executes(context -> {

                                                                    CustomBlock block = context.getArgument("block", CustomBlock.class);
                                                                    block.editAndSave(customBlock -> {

                                                                        customBlock.setRegenAlternativeType("custom");
                                                                        customBlock.setRegenAltCustomBlock(context.getArgument("resulting-custom-block", CustomBlock.class).id());

                                                                        customBlock.setRegenAlternativeChance(FloatArgumentType.getFloat(context, "chance"));
                                                                        customBlock.setRegenAlternativeTime(IntegerArgumentType.getInteger(context, "regen-time"));
                                                                        customBlock.setRegenAlternativeDelay(IntegerArgumentType.getInteger(context, "regen-delay"));

                                                                        customBlock.setRegenTempBlockType("custom");
                                                                        customBlock.setRegenTempCustomBlock(context.getArgument("temporary-custom-block", CustomBlock.class).id());

                                                                    });

                                                                    context.getSource().getSender().sendRichMessage("<green>Block edited!");
                                                                    return 1;

                                                                }))))))))
                                )
                            )
                            // Block edit args here
                        )
                    )

                    .then(literal("place")
                        .then(argument("block", StringArgumentType.word())
                            .suggests((context, builder) -> {
                                CustomBlock.loadedBlocks().keySet().forEach(builder::suggest);
                                return builder.buildFuture();
                            })
                            .then(argument("position", ArgumentTypes.blockPosition())
                                .executes(context -> {

                                    if (!(context.getSource().getSender() instanceof Player player)) {
                                        context.getSource().getSender().sendRichMessage("<red>You must specify a world!");
                                        return 1;
                                    }

                                    BlockPosition pos = context.getArgument("position", BlockPositionResolver.class).resolve(context.getSource());
                                    String blockId = StringArgumentType.getString(context, "block");
                                    Block block = pos.toLocation(player.getWorld()).getBlock();

                                    CustomBlock.setCustomBlock(block, blockId);

                                    return 1;

                                })))
                    )

                    .then(literal("fill")
                        .then(argument("block", CustomBlockArgument.blockArgument())
                            .then(argument("pos1", ArgumentTypes.blockPosition())
                                .then(argument("pos2", ArgumentTypes.blockPosition())
                                    .executes(context -> {

                                        CustomBlock customBlock = context.getArgument("block", CustomBlock.class);
                                        BlockPosition pos1 = context.getArgument("pos1", BlockPositionResolver.class).resolve(context.getSource());
                                        BlockPosition pos2 = context.getArgument("pos2", BlockPositionResolver.class).resolve(context.getSource());
                                        World world = context.getSource().getLocation().getWorld();

                                        for (int x = Math.min(pos1.blockX(), pos2.blockX()); x <= Math.max(pos1.blockX(), pos2.blockX()); x++) {
                                            for (int y = Math.min(pos1.blockY(), pos2.blockY()); y <= Math.max(pos1.blockY(), pos2.blockY()); y++) {
                                                for (int z = Math.min(pos1.blockZ(), pos2.blockZ()); z <= Math.max(pos1.blockZ(), pos2.blockZ()); z++) {

                                                    CustomBlock.setCustomBlock(world.getBlockAt(x, y, z), customBlock.id());

                                                }
                                            }
                                        }

                                        return 1;

                                    })
                                    .then(argument("replace", ArgumentTypes.blockState())
                                        .executes(context -> {

                                            CustomBlock customBlock = context.getArgument("block", CustomBlock.class);
                                            BlockPosition pos1 = context.getArgument("pos1", BlockPositionResolver.class).resolve(context.getSource());
                                            BlockPosition pos2 = context.getArgument("pos2", BlockPositionResolver.class).resolve(context.getSource());
                                            World world = context.getSource().getLocation().getWorld();
                                            Material material = context.getArgument("replace", BlockState.class).getType();

                                            for (int x = Math.min(pos1.blockX(), pos2.blockX()); x <= Math.max(pos1.blockX(), pos2.blockX()); x++) {
                                                for (int y = Math.min(pos1.blockY(), pos2.blockY()); y <= Math.max(pos1.blockY(), pos2.blockY()); y++) {
                                                    for (int z = Math.min(pos1.blockZ(), pos2.blockZ()); z <= Math.max(pos1.blockZ(), pos2.blockZ()); z++) {

                                                        Block block = world.getBlockAt(x, y, z);
                                                        if (block.getType().equals(material)) CustomBlock.setCustomBlock(block, customBlock.id());

                                                    }
                                                }
                                            }

                                            return 1;

                                        })))))
                    )

                    .then(literal("give")
                        .then(argument("block", CustomBlockArgument.blockArgument())
                            .executes(context -> {

                                if (!(context.getSource().getSender() instanceof Player player)) return 1;

                                CustomBlock customBlock = context.getArgument("block", CustomBlock.class);
                                Material material = customBlock.iconMaterial();
                                Component name = customBlock.name();

                                ItemStack item = ItemStack.of(material);
                                item.setData(DataComponentTypes.ITEM_NAME, name);
                                if (customBlock.texture() != null) item.setData(DataComponentTypes.ITEM_MODEL, customBlock.texture());
                                item.editPersistentDataContainer(pdc -> pdc.set(AdvancedMining.PLACED_BLOCK_KEY, PersistentDataType.STRING, customBlock.id()));

                                player.give(item);

                                return 1;

                            }))
                    )

                    .then(literal("set-hand")
                        .then(argument("block", StringArgumentType.word())
                            .suggests((context, builder) -> {
                                CustomBlock.loadedBlocks().keySet().forEach(builder::suggest);
                                return builder.buildFuture();
                            })
                            .executes(context -> {

                                String blockId = StringArgumentType.getString(context, "block");
                                if (!(context.getSource().getSender() instanceof Player player)) return 1;

                                ItemStack item = player.getInventory().getItemInMainHand();
                                item.editPersistentDataContainer(pdc -> pdc.set(AdvancedMining.PLACED_BLOCK_KEY, PersistentDataType.STRING, blockId));

                                context.getSource().getSender().sendRichMessage("<green>The block you're holding is now " + blockId);

                                return 1;

                            })
                        ))

                    .then(literal("set-default")
                        .then(argument("material", ArgumentTypes.blockState())
                            .then(argument("block", CustomBlockArgument.blockArgument())
                                .executes(context -> {

                                    DefaultBlocks.defaultBlocks().put(
                                        context.getArgument("material", BlockState.class).getType(),
                                        context.getArgument("block", CustomBlock.class).id()
                                    );
                                    DefaultBlocks.saveToFile();

                                    context.getSource().getSender().sendRichMessage("<green>Set default block!");

                                    return 1;

                                }))))

                )

                .then(literal("item")
                    .then(literal("hand").requires(source -> source.getSender() instanceof Player)

                        .then(literal("update-placeholders")
                            .executes(context -> {

                                Player player = (Player) context.getSource().getSender();
                                ItemStack item = player.getInventory().getItemInMainHand();

                                List<Component> loreList = item.lore();
                                if (loreList == null) return 1;
                                ArrayList<Component> newLore = new ArrayList<>();

                                loreList.forEach(component -> {
                                    if (component instanceof TextComponent textComponent) {
                                        newLore.add(textComponent.content(PlaceholderAPI.setPlaceholders(player, textComponent.content())));
                                    } else newLore.add(component);
                                });

                                item.lore(newLore);

                                player.sendRichMessage("<green>Item lore updated!");

                                return 1;

                            }))

                        .then(literal("set-type")
                            .then(literal("tool")
                                .executes(context -> {

                                    Player player = (Player) context.getSource().getSender();
                                    ItemStack item = player.getInventory().getItemInMainHand();

                                    item.editPersistentDataContainer(pdc -> pdc.set(PlayerStats.ITEM_TYPE_KEY, PersistentDataType.STRING, "tool"));

                                    player.sendRichMessage("<green>Tool set!");

                                    return 1;

                                })
                                .then(argument("mining-speed", FloatArgumentType.floatArg(0))
                                    .then(argument("breaking-power", IntegerArgumentType.integer(0))
                                        .executes(context -> {

                                            Player player = (Player) context.getSource().getSender();
                                            ItemStack item = player.getInventory().getItemInMainHand();

                                            item.editPersistentDataContainer(pdc -> {
                                                pdc.set(PlayerStats.ITEM_TYPE_KEY, PersistentDataType.STRING, "tool");
                                                pdc.set(AdvancedMining.MINING_SPEED_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "mining-speed"));
                                                pdc.set(AdvancedMining.BREAKING_POWER_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "breaking-power"));
                                            });

                                            player.sendRichMessage("<green>Tool set!");

                                            return 1;

                                        })
                                        .then(argument("tool-type", StringArgumentType.word())
                                            .executes(context -> {

                                                Player player = (Player) context.getSource().getSender();
                                                ItemStack item = player.getInventory().getItemInMainHand();

                                                item.editPersistentDataContainer(pdc -> {
                                                    pdc.set(PlayerStats.ITEM_TYPE_KEY, PersistentDataType.STRING, "tool");
                                                    pdc.set(AdvancedMining.MINING_SPEED_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "mining-speed"));
                                                    pdc.set(AdvancedMining.BREAKING_POWER_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "breaking-power"));
                                                    pdc.set(AdvancedMining.TOOL_TYPE_KEY, PersistentDataType.STRING, StringArgumentType.getString(context, "tool-type"));
                                                });

                                                player.sendRichMessage("<green>Tool set!");

                                                return 1;

                                            }))))
                            )
                            .then(literal("other")
                                .then(argument("type", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        builder.suggest("armor");
                                        builder.suggest("offhand");
                                        builder.suggest("accessory");
                                        return builder.buildFuture();
                                    })
                                    .executes(context -> {

                                        Player player = (Player) context.getSource().getSender();
                                        ItemStack item = player.getInventory().getItemInMainHand();

                                        item.editPersistentDataContainer(pdc ->
                                            pdc.set(PlayerStats.ITEM_TYPE_KEY, PersistentDataType.STRING, StringArgumentType.getString(context, "type")));

                                        player.sendRichMessage("<green>Tool set!");

                                        return 1;

                                    })))
                        )
                        .then(literal("set-stats")
                            .then(literal("can-break")
                                .then(literal("add-block")
                                    .then(argument("value", CustomBlockArgument.blockArgument())
                                        .executes(context -> {

                                            CustomBlock customBlock = context.getArgument("value", CustomBlock.class);
                                            PlayerStats.editToolWithCommandContext(context, pdc -> {
                                                ArrayList<String> blocks = new ArrayList<>(pdc.getOrDefault(PlayerStats.CAN_BREAK_KEY, PersistentDataType.LIST.strings(), List.of()));
                                                blocks.add(customBlock.id());
                                                pdc.set(PlayerStats.CAN_BREAK_KEY, PersistentDataType.LIST.strings(), blocks);
                                            });

                                            return 1;

                                        })))
                                .then(literal("remove-block")
                                    .then(argument("value", CustomBlockArgument.blockArgument())
                                        .executes(context -> {

                                            CustomBlock customBlock = context.getArgument("value", CustomBlock.class);
                                            PlayerStats.editToolWithCommandContext(context, pdc -> {
                                                ArrayList<String> blocks = new ArrayList<>(pdc.getOrDefault(PlayerStats.CAN_BREAK_KEY, PersistentDataType.LIST.strings(), List.of()));
                                                blocks.remove(customBlock.id());
                                                pdc.set(PlayerStats.CAN_BREAK_KEY, PersistentDataType.LIST.strings(), blocks);
                                            });

                                            return 1;

                                        }))))
                            .then(literal("can-break-exclusive")
                                .then(argument("value", BoolArgumentType.bool())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.TOOL_CAN_BREAK_EXCLUSIVE_KEY, PersistentDataType.BOOLEAN, BoolArgumentType.getBool(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("uses-durability")
                                .then(argument("value", BoolArgumentType.bool())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.USES_DURABILITY_KEY, PersistentDataType.BOOLEAN, BoolArgumentType.getBool(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("miningSpeed")
                                .then(argument("value", FloatArgumentType.floatArg())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(AdvancedMining.MINING_SPEED_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("miningFortune")
                                .then(argument("value", FloatArgumentType.floatArg())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.MINING_FORTUNE_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("breakingPower")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(AdvancedMining.BREAKING_POWER_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("minXpDropBonus")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.MIN_XP_DROP_BONUS_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("maxXpDropBonus")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.MAX_XP_DROP_BONUS_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("miningSpread")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.MINING_SPREAD_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("fortuneLevel")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.FORTUNE_LEVEL_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("dropMinAmountBonus")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.DROP_MIN_BONUS_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("dropMaxAmountBonus")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.DROP_MAX_BONUS_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("dropRollsBonus")
                                .then(argument("value", IntegerArgumentType.integer())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.DROP_ROLLS_BONUS_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("dropChanceBonus")
                                .then(argument("value", FloatArgumentType.floatArg())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.DROP_CHANCE_BONUS_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("hasTelekinesis")
                                .then(argument("value", BoolArgumentType.bool())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.TELEKINESIS_KEY, PersistentDataType.BOOLEAN, BoolArgumentType.getBool(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("hasSilkTouch")
                                .then(argument("value", BoolArgumentType.bool())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(PlayerStats.SILK_TOUCH_KEY, PersistentDataType.BOOLEAN, BoolArgumentType.getBool(context, "value")));
                                        return 1;
                                    })))
                            .then(literal("toolType")
                                .then(argument("value", StringArgumentType.word())
                                    .executes(context -> {
                                        PlayerStats.editToolWithCommandContext(context, pdc ->
                                            pdc.set(AdvancedMining.TOOL_TYPE_KEY, PersistentDataType.STRING, StringArgumentType.getString(context, "value")));
                                        return 1;
                                    })))
                        )
                    )
                    .then(literal("give")
                        .then(argument("player", ArgumentTypes.players())
                            .then(argument("item", ArgumentTypes.itemStack())
                                .then(argument("mining-speed", FloatArgumentType.floatArg(0))
                                    .then(argument("breaking-power", IntegerArgumentType.integer(0))
                                        .then(argument("tool-type", StringArgumentType.word())
                                            .executes(context -> {

                                                List<Player> players = context.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(context.getSource());

                                                ItemStack item = context.getArgument("item", ItemStack.class);
                                                item.editPersistentDataContainer(pdc -> {
                                                    pdc.set(AdvancedMining.MINING_SPEED_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "mining-speed"));
                                                    pdc.set(AdvancedMining.BREAKING_POWER_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "breaking-power"));
                                                    pdc.set(AdvancedMining.TOOL_TYPE_KEY, PersistentDataType.STRING, StringArgumentType.getString(context, "tool-type"));
                                                });

                                                players.forEach(player -> player.give(item));

                                                return 1;

                                            }))
                                        .executes(context -> {

                                            List<Player> players = context.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(context.getSource());

                                            ItemStack item = context.getArgument("item", ItemStack.class);
                                            item.editPersistentDataContainer(pdc -> {
                                                pdc.set(AdvancedMining.MINING_SPEED_KEY, PersistentDataType.FLOAT, FloatArgumentType.getFloat(context, "mining-speed"));
                                                pdc.set(AdvancedMining.BREAKING_POWER_KEY, PersistentDataType.INTEGER, IntegerArgumentType.getInteger(context, "breaking-power"));
                                            });

                                            players.forEach(player -> player.give(item));

                                            return 1;

                                        })))))
                    )

                    .then(literal("set-default-tool")
                        .then(argument("item", ArgumentTypes.itemStack())
                            .then(argument("mining-speed", FloatArgumentType.floatArg(0))
                                .then(argument("breaking-power", IntegerArgumentType.integer(0))

                                    .executes(context -> {

                                        DefaultTools.addDefaultTool(
                                            context.getArgument("item", ItemStack.class).getType(),
                                            FloatArgumentType.getFloat(context, "mining-speed"),
                                            IntegerArgumentType.getInteger(context, "breaking-power"),
                                            ""
                                        );
                                        DefaultTools.saveToFile();

                                        context.getSource().getSender().sendRichMessage("<green>Default tool added!");

                                        return 1;

                                    })

                                    .then(argument("tool-type", StringArgumentType.word())
                                        .executes(context -> {

                                            DefaultTools.addDefaultTool(
                                                context.getArgument("item", ItemStack.class).getType(),
                                                FloatArgumentType.getFloat(context, "mining-speed"),
                                                IntegerArgumentType.getInteger(context, "breaking-power"),
                                                StringArgumentType.getString(context, "tool-type")
                                            );
                                            DefaultTools.saveToFile();

                                            context.getSource().getSender().sendRichMessage("<green>Default tool added!");

                                            return 1;

                                        })))))

                    )
                    .then(literal("print-stats")
                        .then(literal("hand").requires(source -> source.getSender() instanceof Player)
                            .executes(context -> {

                                Player player = (Player) context.getSource().getSender();
                                ItemStack item = player.getInventory().getItemInMainHand();
                                PlayerStats stats = new PlayerStats(null);
                                stats.addStatsFromItem(item);

                                context.getSource().getSender().sendMessage(stats.toString());

                                return 1;

                            }))
                        .then(literal("player")
                            .then(argument("player", ArgumentTypes.player())
                                .executes(context -> {

                                    Player player = context.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(context.getSource()).getFirst();
                                    PlayerStats stats = new PlayerStats(player);
                                    stats.calculateStats();

                                    context.getSource().getSender().sendMessage(stats.toString());

                                    return 1;

                                }))))

                )

                .then(literal("drops")
                    .then(literal("list-entries")
                        .then(argument("name", BlockDropsArgument.dropsArgument())
                            .executes(context -> {

                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                if (blockDrops.entries().isEmpty()) {
                                    context.getSource().getSender().sendRichMessage("<green>This Block Drop is empty!");
                                    return 1;
                                }

                                TextComponent.Builder text = Component.text().append(Component.text("Displaying entries of drop '" + blockDrops.id() + "': ").color(NamedTextColor.GREEN));

                                for (BlockDrops.Entry entry : blockDrops.entries()) {

                                    text.appendNewline();
                                    text
                                        .append(Component.text("+ [").color(NamedTextColor.WHITE))
                                        .append(Component.text(entry.id()).color(NamedTextColor.AQUA)).append(Component.text("]: Item: ").color(NamedTextColor.WHITE))
                                        .append(entry.item().displayName())
                                        .append(Component.text(" Chance: " + entry.chance()))
                                        .append(Component.text(" Amount: " + entry.minAmount() + "~" + entry.maxAmount()))
                                        .append(Component.text(" AffectedByFortune: " + entry.affectedByFortune()))
                                        .append(Component.text(" SilkTouchOnly: " + entry.silkTouchOnly()))
                                        .append(Component.text(" NoRollByDefault: " + entry.noRollByDefault()))
                                    ;

                                    if (!entry.extraDrops().isEmpty()) {
                                        text.append(Component.text(" ExtraDrops: ["));
                                        for (String extra : entry.extraDrops()) text.append(Component.text(extra + " "));
                                        text.append(Component.text("]"));
                                    }

                                }

                                context.getSource().getSender().sendMessage(text);

                                //Displaying entries of drop []:
                                //+ [ID]: [item] [chance] [amount] [abf] [so] [noRollByDef] extras: [ext]

                                return 1;

                            }))
                    )
                    .then(literal("create")
                        .then(argument("name", StringArgumentType.word())
                            .executes(context -> {

                                BlockDrops blockDrops = new BlockDrops(StringArgumentType.getString(context, "name"));
                                BlockDrops.loadedDrops().put(blockDrops.id(), blockDrops);
                                blockDrops.saveToFile();
                                blockDrops.loadDropsMap();

                                context.getSource().getSender().sendRichMessage("<green>Block drop created!");

                                return 1;

                            }))
                    )
                    .then(literal("edit")
                        .then(argument("name", BlockDropsArgument.dropsArgument())

                            .then(literal("add-entry")
                                .then(argument("id", StringArgumentType.word())
                                    .then(argument("chance", FloatArgumentType.floatArg(0f, 1f))
                                        .then(argument("item", ArgumentTypes.itemStack())
                                            .then(argument("min-amount", IntegerArgumentType.integer(1))
                                                .then(argument("max-amount", IntegerArgumentType.integer(1))
                                                    .executes(context -> {

                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                        blockDrops.entries().add(new BlockDrops.Entry(
                                                            StringArgumentType.getString(context, "id"),
                                                            context.getArgument("item", ItemStack.class),
                                                            IntegerArgumentType.getInteger(context, "min-amount"),
                                                            IntegerArgumentType.getInteger(context, "max-amount"),
                                                            FloatArgumentType.getFloat(context, "chance")
                                                        ));

                                                        blockDrops.saveToFile();
                                                        blockDrops.loadDropsMap();

                                                        context.getSource().getSender().sendRichMessage("<green>Entry added to Block Drop!");

                                                        return 1;

                                                    }))))
                                        .then(literal("hand")
                                            .requires(source -> source.getSender() instanceof Player)
                                            .then(argument("min-amount", IntegerArgumentType.integer(1))
                                                .then(argument("max-amount", IntegerArgumentType.integer(1))
                                                    .executes(context -> {

                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                        Player player = (Player) context.getSource().getSender();
                                                        ItemStack itemStack = player.getInventory().getItemInMainHand();
                                                        if (itemStack.isEmpty()) return 1;

                                                        blockDrops.entries().add(new BlockDrops.Entry(
                                                            StringArgumentType.getString(context, "id"),
                                                            itemStack,
                                                            IntegerArgumentType.getInteger(context, "min-amount"),
                                                            IntegerArgumentType.getInteger(context, "max-amount"),
                                                            FloatArgumentType.getFloat(context, "chance")
                                                        ));

                                                        blockDrops.saveToFile();
                                                        blockDrops.loadDropsMap();

                                                        context.getSource().getSender().sendRichMessage("<green>Entry added to Block Drop!");

                                                        return 1;

                                                    }))))))
                            )
                            .then(literal("edit-entry")
                                .then(argument("id", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                        blockDrops.entries().forEach(entry -> {if (entry.id() != null) builder.suggest(entry.id());});
                                        return builder.buildFuture();
                                    })

                                    .then(literal("item")
                                        .then(argument("new-item", ArgumentTypes.itemStack())
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setItem(context.getArgument("new-item", ItemStack.class)));

                                                return 1;

                                            }))
                                        .then(literal("hand")
                                            .requires(commandSourceStack -> commandSourceStack.getExecutor() instanceof Player)
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                Player player = (Player) context.getSource().getExecutor();
                                                if (player == null) return 1;

                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setItem(player.getInventory().getItemInMainHand()));

                                                return 1;

                                            }))
                                    )
                                    .then(literal("chance")
                                        .then(argument("new-chance", FloatArgumentType.floatArg(0f, 1f))
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setChance(FloatArgumentType.getFloat(context, "new-chance")));

                                                return 1;

                                            }))
                                    )
                                    .then(literal("drop-amount")
                                        .then(argument("min-amount", IntegerArgumentType.integer(0))
                                            .then(argument("max-amount", IntegerArgumentType.integer(0))
                                                .executes(context -> {

                                                    BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                    blockDrops.modifyWithCommandContext(context, "id", entry -> {
                                                        entry.setMinAmount(IntegerArgumentType.getInteger(context, "min-amount"));
                                                        entry.setMaxAmount(IntegerArgumentType.getInteger(context, "max-amount"));
                                                    });

                                                    return 1;

                                                })))
                                    )
                                    .then(literal("affected-by-fortune")
                                        .then(argument("value", BoolArgumentType.bool())
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setAffectedByFortune(BoolArgumentType.getBool(context, "value")));

                                                return 1;

                                            }))
                                    )
                                    .then(literal("silk-touch-only")
                                        .then(argument("value", BoolArgumentType.bool())
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setSilkTouchOnly(BoolArgumentType.getBool(context, "value")));

                                                return 1;

                                            }))
                                    )
                                    .then(literal("dont-roll-by-default")
                                        .then(argument("value", BoolArgumentType.bool())
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.setNoRollByDefault(BoolArgumentType.getBool(context, "value")));

                                                return 1;

                                            }))
                                    )
                                    .then(literal("add-extra-drop")
                                        .then(argument("entry-id", StringArgumentType.word())
                                            .suggests((context, builder) -> {
                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                blockDrops.entries().forEach(entry -> {if (entry.id() != null) builder.suggest(entry.id());});
                                                return builder.buildFuture();
                                            })
                                            .then(literal("first")
                                                .executes(context -> {

                                                    BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                    blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                        entry.extraDrops().addFirst(StringArgumentType.getString(context, "entry-id")));

                                                    blockDrops.loadDropsMap();

                                                    return 1;

                                                }))
                                            .then(literal("last")
                                                .executes(context -> {

                                                    BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                    blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                        entry.extraDrops().addLast(StringArgumentType.getString(context, "entry-id")));

                                                    blockDrops.loadDropsMap();

                                                    return 1;

                                                }))
                                            .then(literal("replace")
                                                .then(argument("replaced-entry-id", StringArgumentType.word())
                                                    .suggests((context, builder) -> {
                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                        BlockDrops.Entry entry = blockDrops.entryMap().get(StringArgumentType.getString(context, "id"));
                                                        if (entry == null) return builder.buildFuture();
                                                        entry.extraDrops().forEach(builder::suggest);
                                                        return builder.buildFuture();
                                                    })
                                                    .executes(context -> {

                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                        blockDrops.modifyWithCommandContext(context, "id", entry -> {
                                                            int index = entry.extraDrops().indexOf(StringArgumentType.getString(context, "entry-id"));
                                                            if (index > -1) entry.extraDrops().set(index, StringArgumentType.getString(context, "replaced-entry-id"));
                                                        });

                                                        blockDrops.loadDropsMap();

                                                        return 1;

                                                    })))
                                            .then(literal("insert-after")
                                                .then(argument("after-entry-id", StringArgumentType.word())
                                                    .suggests((context, builder) -> {
                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                        BlockDrops.Entry entry = blockDrops.entryMap().get(StringArgumentType.getString(context, "id"));
                                                        if (entry == null) return builder.buildFuture();
                                                        entry.extraDrops().forEach(builder::suggest);
                                                        return builder.buildFuture();
                                                    })
                                                    .executes(context -> {

                                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                        blockDrops.modifyWithCommandContext(context, "id", entry -> {
                                                            int index = entry.extraDrops().indexOf(StringArgumentType.getString(context, "entry-id"));
                                                            entry.extraDrops().add(index+1, StringArgumentType.getString(context, "after-entry-id"));
                                                        });

                                                        blockDrops.loadDropsMap();

                                                        return 1;

                                                    })
                                                )))
                                    )
                                    .then(literal("remove-extra-drop")
                                        .then(argument("entry-id", StringArgumentType.word())
                                            .suggests((context, builder) -> {
                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                BlockDrops.Entry entry = blockDrops.entryMap().get(StringArgumentType.getString(context, "id"));
                                                if (entry == null) return builder.buildFuture();
                                                entry.extraDrops().forEach(builder::suggest);
                                                return builder.buildFuture();
                                            })
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                                blockDrops.modifyWithCommandContext(context, "id", entry ->
                                                    entry.extraDrops().remove(StringArgumentType.getString(context, "entry-id")));

                                                blockDrops.loadDropsMap();

                                                return 1;

                                            })))
                                    .then(literal("change-id")
                                        .then(argument("new-id", StringArgumentType.word())
                                            .executes(context -> {

                                                BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                                blockDrops.changeEntryId(StringArgumentType.getString(context, "id"), StringArgumentType.getString(context, "new-id"));

                                                context.getSource().getSender().sendRichMessage("<green>Changed entry Id!");

                                                return 1;

                                            })))))

                            .then(literal("remove-entry")
                                .then(argument("entry-id", StringArgumentType.word())
                                    .suggests((context, builder) -> {
                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");
                                        blockDrops.entries().forEach(entry -> {if (entry.id() != null) builder.suggest(entry.id());});
                                        return builder.buildFuture();
                                    })
                                    .executes(context -> {

                                        BlockDrops blockDrops = BlockDropsArgument.getBlockDrops(context, "name");

                                        BlockDrops.Entry entry = blockDrops.entryMap().get(StringArgumentType.getString(context, "entry-id"));
                                        if (entry == null) {
                                            context.getSource().getSender().sendRichMessage("<red>That entry doesn't exist");
                                            return 1;
                                        }

                                        blockDrops.entries().remove(entry);
                                        blockDrops.loadDropsMap();
                                        blockDrops.saveToFile();

                                        context.getSource().getSender().sendRichMessage("<green>Block Drop Entry removed!");

                                        return 1;

                                    }))))
                    )
                    .then(literal("simulate")
                        .then(argument("drops", BlockDropsArgument.dropsArgument())
                            .then(argument("times", IntegerArgumentType.integer(1))
                                .then(argument("player", ArgumentTypes.player())
                                    .executes(commandContext -> {

                                        BlockDrops drops = BlockDropsArgument.getBlockDrops(commandContext, "drops");
                                        int times = IntegerArgumentType.getInteger(commandContext, "times");
                                        Player player = commandContext.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(commandContext.getSource()).getFirst();

                                        PlayerStats playerStats = new PlayerStats(player);
                                        playerStats.calculateStats();

                                        TextComponent.Builder text = Component.text().append(Component.text("Simulation results: "));

                                        for (int i = 1; i <= times; i++) {
                                            ItemStack[] rolled = drops.rollDrops(playerStats);
                                            text.append(Component.text("\n" + i + ": "));
                                            for (ItemStack item : rolled) text.append(Component.text(item.getAmount() + "x ")).append(item.displayName()).append(Component.text(", "));
                                        }

                                        commandContext.getSource().getSender().sendMessage(text.asComponent());

                                        return 1;

                                    }))
                                .executes(commandContext -> {

                                    BlockDrops drops = BlockDropsArgument.getBlockDrops(commandContext, "drops");
                                    int times = IntegerArgumentType.getInteger(commandContext, "times");

                                    TextComponent.Builder text = Component.text().append(Component.text("Simulation results: "));

                                    for (int i = times; i > 0; i--) {
                                        ItemStack[] rolled = drops.rollDrops();
                                        text.append(Component.text("\n" + i + ": "));
                                        for (ItemStack item : rolled) text.append(Component.text(item.getAmount() + "x ")).append(item.displayName()).append(Component.text(", "));
                                    }

                                    return 1;

                                }))))
                )

                .then(literal("reload")
                    .executes(context -> {

                        AdvancedMining.getInstance().loadConfig();
                        context.getSource().getSender().sendRichMessage("<green>Config reloaded!");
                        return 1;

                    }))

                .build()

        ));

    }

}
