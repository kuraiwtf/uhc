package dev.kurai.uhc.module.role;

import dev.kurai.uhc.profile.Profile;

public interface RoleAttributor {

    void attribute(final Profile profile, final RoleMeta meta);

    void release(final Profile profile);
}
