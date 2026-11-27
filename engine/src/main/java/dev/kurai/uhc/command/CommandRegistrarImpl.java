package dev.kurai.uhc.command;

import com.google.common.collect.Lists;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.command.annotation.Command;
import dev.kurai.uhc.command.annotation.CommandMeta;
import dev.kurai.uhc.command.annotation.DefaultCommand;
import dev.kurai.uhc.command.annotation.SubCommand;
import dev.kurai.uhc.command.argument.ArgumentResolverRegistrar;
import dev.kurai.uhc.command.argument.ArgumentResolverRegistrarImpl;
import dev.kurai.uhc.command.argument.annotation.Argument;
import dev.kurai.uhc.command.argument.data.ArgumentData;
import dev.kurai.uhc.command.impl.SubCommandData;
import org.bukkit.Bukkit;

public final class CommandRegistrarImpl implements CommandRegistrar {

    private final ArgumentResolverRegistrar argumentResolverRegistrar;
    private PermissionProvider permissionProvider;
    private UsageProvider usageProvider;

    public CommandRegistrarImpl(final UltraHardcoreAPI ultraHardcore) {
        this.argumentResolverRegistrar = new ArgumentResolverRegistrarImpl();
        this.permissionProvider = new BuiltinPermissionProvider();
        this.usageProvider = new BuiltinUsageProvider();
    }

    @Override
    public ArgumentResolverRegistrar getArgumentResolverRegistrar() {
        return this.argumentResolverRegistrar;
    }

    @Override
    public PermissionProvider getPermissionProvider() {
        return this.permissionProvider;
    }

    @Override
    public void setPermissionProvider(final PermissionProvider permissionProvider) {
        this.permissionProvider = permissionProvider;
    }

    @Override
    public UsageProvider getUsageProvider() {
        return this.usageProvider;
    }

    @Override
    public void setUsageProvider(final UsageProvider usageProvider) {
        this.usageProvider = usageProvider;
    }

    @Override
    public void registerCommand(final Object command) {
        this.registerOrphanCommand(command);

        if (command.getClass().isAnnotationPresent(Command.class)) {
            this.registerParentCommand(command);
        }
    }

    private void registerParentCommand(final Object object) {
        this.registerCommand(object.getClass().getAnnotation(Command.class).value(), object);
    }

    @Override
    public void registerCommand(final CommandMeta meta, final Object... handlers) {
        final var subCommands = Lists.<SubCommandData>newArrayList();
        SubCommandData defaultCommand = null;

        for (final var object : handlers) {
            for (final var method : object.getClass().getDeclaredMethods()) {
                final var subCommand = method.getAnnotation(SubCommand.class);
                final var isDefault = method.isAnnotationPresent(DefaultCommand.class);
                if (subCommand == null && !isDefault) {
                    continue;
                }

                final var arguments = Lists.<ArgumentData>newArrayList();

                for (var i = 1; i < method.getParameters().length; i++) {
                    final var argument = method.getParameters()[i].getAnnotation(Argument.class);
                    arguments.add(new ArgumentData(argument.name(), argument.defaultValue()));
                }

                if (isDefault) {
                    if (defaultCommand != null) {
                        throw new IllegalStateException("Multiple @DefaultCommand for /" + meta.name());
                    }
                    defaultCommand = new SubCommandData(meta, object, method, arguments);
                }

                if (subCommand != null) {
                    subCommands.add(new SubCommandData(subCommand.value(), object, method, arguments));
                }
            }
        }

        this.registerCommand(
                new UltraHardcoreParentCommand(meta, this, subCommands, defaultCommand));
    }

    private void registerOrphanCommand(final Object object) {
        for (final var method : object.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Command.class)) {
                continue;
            }

            final var commandMeta = method.getAnnotation(Command.class).value();
            final var arguments = Lists.<ArgumentData>newArrayList();

            for (var i = 1; i < method.getParameters().length; i++) {
                final var argument = method.getParameters()[i].getAnnotation(Argument.class);
                arguments.add(new ArgumentData(argument.name(), argument.defaultValue()));
            }

            this.registerCommand(
                    new UltraHardcoreOrphanCommand(commandMeta, this, object, method, arguments));
        }
    }

    private void registerCommand(final org.bukkit.command.Command command) {
        this.unregisterCommand(command.getName());
        command.getAliases().forEach(this::unregisterCommand);

        Bukkit.getCommandMap().register("uhc", command);
    }

    @Override
    public void unregisterCommand(final String name) {
        final var knownCommands = Bukkit.getCommandMap().getKnownCommands();
        knownCommands.remove(name);
        knownCommands.remove("uhc:" + name);
    }
}
