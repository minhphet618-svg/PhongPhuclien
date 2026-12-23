package com.minhphet618.phongphu;

import com.mojang.logging.LogUtils;
import com.minhphet618.phongphu.modules.TrinhPhatNhac;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class PhongPhuAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("PhongPhu");

    @Override
    public void onInitialize() {
        LOG.info("Initializing PhongPhu Client");
        PhongPhuSounds.register();
        Modules.get().add(new TrinhPhatNhac());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.minhphet618.phongphu";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("minhphet618-svg", "PhongPhuclien");
    }
}
