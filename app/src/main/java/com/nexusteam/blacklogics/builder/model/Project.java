package com.nexusteam.blacklogics.builder.model;

import com.nexusteam.blacklogics.builder.logger.Logger;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class Project {
    private File mOutputFile;
    private List<File> mResourcesFiles = new ArrayList<>();
    private List<File> mJavaFiles = new ArrayList<>();
    private File mManifestFile;
    private File mAssetsFile;
    private List<Library> mLibraries;
    private List<File> dexFiles = new ArrayList<>();
    private final List<File> mLibraryResourceFiles = new ArrayList<>();
    private Logger mLogger;
    private BuildSettings mBuildSettings;
    private File mWorkingDirectory;
    
    private String id = "";

    public Project() {
        mBuildSettings = new BuildSettings();
    }

    public List<File> getResourcesFiles() {
        if (mLogger != null) {
            mLogger.d("Project", "Returning resource files: " + mResourcesFiles);
        }
        return mResourcesFiles;
    }

    public void setResourcesFiles(List<File> files) {
        mLibraryResourceFiles.clear();
        mResourcesFiles = new ArrayList<>(files != null ? files : new ArrayList<File>());
        if (mLogger != null) {
            mLogger.d("Project", "Setting resource files. Total resources: " + mResourcesFiles.size());
            for (File file : mResourcesFiles) {
                if (!file.exists() || !file.isDirectory()) {
                    mLogger.w("Project", "Invalid resource directory: " + file.getAbsolutePath());
                } else {
                    mLogger.d("Project", "Added project resource: " + file.getAbsolutePath());
                }
            }
        }
        addLibraryResources();
        if (mLogger != null) {
            mLogger.d("Project", "After adding library resources, total resources: " + mResourcesFiles.size());
        }
    }

    public List<File> getJavaFiles() {
        return mJavaFiles;
    }

    public void setJavaFiles(List<File> files) {
        mJavaFiles = files;
    }

    public void setJavaFile(File file) {
        mJavaFiles.clear();
        mJavaFiles.add(file);
    }

    public File getOutputFile() {
        return mOutputFile;
    }

    public void setOutputFile(File file) {
        mOutputFile = file;
    }

    public File getManifestFile() {
        return mManifestFile;
    }

    public void setManifestFile(File file) {
        mManifestFile = file;
    }

    public File getAssetsFile() {
        return mAssetsFile;
    }

    public void setAssetsFile(File file) {
        mAssetsFile = file;
    }

    public List<Library> getLibraries() {
        return mLibraries;
    }

    public void setLibraries(List<Library> libraries) {
        mResourcesFiles.removeAll(mLibraryResourceFiles);
        mLibraryResourceFiles.clear();

        mLibraries = libraries;
        if (mLogger != null) {
            mLogger.d("Project", "Setting libraries. Count: " + (libraries != null ? libraries.size() : 0));
        }
        addLibraryResources();
        if (libraries != null) {
            for (Library lib : libraries) {
                dexFiles.addAll(lib.getDexFiles());
            }
        }
    }

    public int getMinSdk() {
        return mBuildSettings.getMinSdk();
    }

    public void setMinSdk(int sdk) {
        mBuildSettings.setMinSdk(sdk);
    }

    public int getTargetSdk() {
        return mBuildSettings.getTargetSdk();
    }

    public void setTargetSdk(int sdk) {
        mBuildSettings.setTargetSdk(sdk);
    }

    public int getVersionCode() {
        return mBuildSettings.getVersionCode();
    }

    public void setVersionCode(int code) {
        mBuildSettings.setVersionCode(code);
    }

    public String getVersionName() {
        return mBuildSettings.getVersionName();
    }

    public void setVersionName(String str) {
        mBuildSettings.setVersionName(str);
    }

    public Logger getLogger() {
        return mLogger;
    }

    public void setLogger(Logger logger) {
        mLogger = logger;
    }

    public String getProjectName() {
        return mBuildSettings.getProjectName();
    }

    public void setProjectName(String name) {
        mBuildSettings.setProjectName(name);
    }
    
    public String getPackageName() {
        return mBuildSettings.getPackageName();
    }

    public void setPackageName(String name) {
        mBuildSettings.setPackageName(name);
    }

    public String getProguardFile() {
        return mBuildSettings.getProguardFile() != null ? mBuildSettings.getProguardFile().getAbsolutePath() : null;
    }

    public void setProguardFile(File proguard) {
        mBuildSettings.setProguardFile(proguard);
    }

    public BuildSettings getBuildSettings() {
        return mBuildSettings;
    }

    public void setBuildSettings(BuildSettings settings) {
        this.mBuildSettings = settings;
    }

    public List<File> getDexFiles() {
        return dexFiles;
    }

    public void setDexFiles(List<File> dexFiles) {
        this.dexFiles = dexFiles;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getId() {
        return id;
    }
    
    public File getWorkingDirectory() {
        if (mWorkingDirectory == null) {

            mWorkingDirectory = mOutputFile != null ? mOutputFile : new File(System.getProperty("java.io.tmpdir"));
            if (mLogger != null) {
                mLogger.w("Project", "Working directory not set, using fallback: " + mWorkingDirectory.getAbsolutePath());
            }
        }
        if (mLogger != null) {
            mLogger.d("Project", "Returning working directory: " + mWorkingDirectory.getAbsolutePath());
        }
        return mWorkingDirectory;
    }

    public void setWorkingDirectory(File workingDirectory) {
        this.mWorkingDirectory = workingDirectory;
        if (mLogger != null) {
            mLogger.d("Project", "Set working directory to: " + workingDirectory.getAbsolutePath());
        }
    }

    private void addLibraryResources() {
        if (mLibraries != null) {
            for (Library library : mLibraries) {
                if (library.requiresResourceFile()) {
                    File resFile = library.getResourcesFile();
                    if (resFile != null && resFile.exists() && resFile.isDirectory() && !mResourcesFiles.contains(resFile)) {
                        mResourcesFiles.add(resFile);
                        mLibraryResourceFiles.add(resFile);
                        if (mLogger != null) {
                            mLogger.d("Project", "Added library resource: " + resFile.getAbsolutePath() + " for library: " + library.getName());
                        }
                    } else if (mLogger != null) {
                        mLogger.w("Project", "Library resource not found, invalid, or already included: " + library.getName() + " at " + (resFile != null ? resFile.getAbsolutePath() : "null"));
                    }
                }
            }
        }
        if (mLogger != null) {
            mLogger.d("Project", "Final resource list: " + mResourcesFiles);
        }
    }
}