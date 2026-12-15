# Released under the MIT license (see COPYING.MIT for the terms)
#
# SPDX-License-Identifier: MIT
#

SUMMARY = "Linux Kernel provided by NXP and supported by Community"
DESCRIPTION = "Linux Kernel provided by NXP as the part of release distribution. \
               Main focus is set on i.MX Family Reference Boards. \
               It includes support for many NXP Proprietary IPs (GPU, VPU, IPU). \
               Latest stable Kernel patchlevel is applied and maintained by Community."
HOMEPAGE = "https://github.com/Freescale/linux-fslc"
SECTION = "kernel"

###############################################################################
# This recipe (and corresponding kernel repository and branch) receives updates
# from 3 different sources:
# 1. Stable [linux-6.6.y] branch updates of korg;
# 2. NXP-specific updates via branch [lf-6.6.y] shared via GitHub NXP repo;
# 3. Critical patches, which are not (yet) integrated into either of 2 above
#    sources, but are required to be applied to the kernel tree.
#
# Therefore, there is a need to keep track on the patches which are introduced
# from every source. This could be achieved in this recipe by filling the
# below list with the information once the update is performed from any source.
#
# Once the critical patch gets merged into the stable branch, or NXP-specific
# patches would be covered by the tag - individual entries from sections below
# could be removed.
#
# ------------------------------------------------------------------------------
# 1. Stable (tag or SHA(s))
# ------------------------------------------------------------------------------
#    tag: v6.18.65
#
# ------------------------------------------------------------------------------
# 2. NXP-specific (tag or SHA(s))
# ------------------------------------------------------------------------------
#    tag: lf-6.18.37-2.1.0
#
# ------------------------------------------------------------------------------
# 3. Critical patches (SHA(s))
# ------------------------------------------------------------------------------
# The list includes well-known commits not yet upstreamed. Reverts address merge
# conflicts, prioritizing NXP BSP source code as the latest vendor updates.
# Additional commits may exist to better acommodate yocto builds.
#
# $ git log --oneline  --no-merges v6.18.65.. ^mainline/linux-6.18.y ^NXP/lf-6.18.y
# - 6eca5dde5276a dmaengine: imx-sdma: Refuse RAM scripts before the firmware is loaded
# - 7ef7656eb6b27 dmaengine: imx-sdma: Use the RAM scripts only after the upload succeeds
# - 10e068a851db3 dmaengine: imx-sdma: Stop the engine before unpreparing the clocks
# - 86218dc094428 dmaengine: imx-sdma: Disable the clocks when channel 0 setup fails
# - 9faa79e3790b8 serial: imx: Fall back to PIO if RX DMA cannot start
# - ed4f966c106f1 dmaengine: imx-sdma: Start the engine in probe without runtime PM
# - 19b1b9d635ebf tee: crypto: tee_skcipher: fail init when the TA session does not open
# - 3c483647d1e01 arm64: dts: imx95: Avoid 32-bit PCIe window System RAM overlap
# - d47d72b90c9cb drm/imx: dpu95: add dependency on IMX_DISPMU
# - 05029082c3962 mxc: vpu: hantroenc: Add guard for compat ioctl
# - 292082ad56da7 regulator: pf1550-rpmsg: combine module init paths
# - b3a2acf4b0b9b fix: mfd driver does not compile properly as module
# - f294b40e64ac7 Resolve more conflicts trying to make allyesconfig work
# - ecf00fd8280f3 Remove imx7d_src_init function
# - e351e675ed4fd arm64: dts: imx8mp: align dts for Olimex with NXP's rename of gpu labels
# - a42563621d1d1 media: imx8-isi: add RAW Bayer and grayscale pixel formats
# - 4ae13bfc6ca2c media: imx8-isi: fix source format negotiation
# - ff80ed1598c4a media: imx8mp-csi: clear GASKET data type before updating format
# - e41fea806a2e9 arm64: dts: imx8mp: CANbus transciever control for Olimex
# - 5c928f76b2998 arm64: dts: imx8mp: Fix Olimex EVK/SOM CSI pins
# - 28ecd525460cd imx8mp-olimex.dts: Olimex iMX8MP-SOM-EVB-IND
# - 799b8cdc006e4 drm/imx: lcdifv3: Fix videomode settings
# - e8d7910da8fac drm: of: Fix build without CONFIG_OF
# - 900dbbfc0d8d8 arm64: dts: imx8mm-evk-qca-wifi: enable support for bluetooth
# - b94dd9478717e gpu: drm: cadence: select hdmi helper
# - 7f6f66990e131 of: enable using OF_DYNAMIC without OF_UNITTEST
# - 0e87674352943 arm64: dts: imx8mq: drop cpu-idle-states
# - 0190cfd1945a8 hwrng: optee: support generic crypto

#
# NOTE to upgraders:
# This recipe should NOT collect individual patches, they should be applied to
# the linux-fslc kernel tree on the corresponding branch, and tracking
# information should be properly filled in above.
###############################################################################

require linux-imx.inc

KBRANCH = "6.18-2.1.x-imx"
SRC_URI = "git://github.com/Freescale/linux-fslc.git;branch=${KBRANCH};protocol=https"
SRCREV = "1154fe39ade2dff241cd80b35aeaa664e1fdd3c3"

SRC_URI += "file://defconfig file://0001-Add_Engicam_HSC_dts-6.18.patch file://csf_linux_img.txt "


# PV is defined in the base in linux-imx.inc file and uses the LINUX_VERSION definition
# required by kernel-yocto.bbclass.
#
# LINUX_VERSION define should match to the kernel version referenced by SRC_URI and
# should be updated once patchlevel is merged.
LINUX_VERSION = "6.18.68"

# Strip +git suffixes so NVD version range checks evaluate against correct version
CVE_VERSION = "${LINUX_VERSION}"
# Use exclusions manually updated from database to prevent false positives:
# -) clone latest https://github.com/CVEProject/cvelistV5
# -) get scarthgap generate-cve-exclusions.py (openembedded-core/meta/recipes-kernel/linux)
# -) generate with script, converting to old kirkstone format (CVE_CHECK_IGNORE)
#     python3 generate-cve-exclusions.py cvelistV5 ${CVE_VERSION} |
#        sed -E 's/^CVE_STATUS\[(CVE-[0-9-]+)\].*/CVE_CHECK_IGNORE += "\1"/' > cve-exclusion_${CVE_VERSION}.inc
#
require cve-exclusion_${CVE_VERSION}.inc

# Custom Higeco Version ID
PV = "${LINUX_VERSION}-HSC-1"
PR = "r0"
LOCALVERSION = "+"


# KBUILD_DEFCONFIG:mx6-generic-bsp = "imx_v7_defconfig"
# KBUILD_DEFCONFIG:mx7-generic-bsp = "imx_v7_defconfig"
# KBUILD_DEFCONFIG:mx8-generic-bsp = "imx_v8_defconfig"
# KBUILD_DEFCONFIG:mx9-generic-bsp = "imx_v8_defconfig"

DEFAULT_PREFERENCE = "1"

COMPATIBLE_MACHINE = "(imx-generic-bsp)"

# Additional parts to generate container and sign it (if csfsigned override is present)
# See also imx-boot recipe for more details!
DEPENDS:csfsigned += "imx-boot openssl-native"

BOOT_TOOLS = "imx-boot-tools"

do_install:append:csfsigned() {
    if [ -n "${SIGN_KERNEL}" ]; then
      if [ -n "${CSFPATH}" ]; then
         # Copy CSF configuration part
         cp ${WORKDIR}/csf_linux_img.txt ${CSFPATH}
         # Create container with kernel and DTB
         ${DEPLOY_DIR_IMAGE}/${BOOT_TOOLS}/mkimage_imx8.csf -soc QX -rev B0 -c -ap arch/arm64/boot/Image a53 0x80280000 --data arch/arm64/boot/dts/engicam/imx8xq-icore-starterkit.dtb a53 0x83000000 -out ${CSFPATH}/flash_os.bin
         # Sign image in container with CSF tool
         cd ${CSFPATH}
         ./linux64/bin/cst -i csf_linux_img.txt -o os_cntr_signed.bin
         # Copy for delivery in package and in images for WIC
         install -m 0644 os_cntr_signed.bin ${D}/boot
         # This would be better to have it in a do_deploy I believe
         cp os_cntr_signed.bin ${DEPLOY_DIR_IMAGE}
         # Delete unsigned image now, so it will not be packed in image-image automatically
         rm ${D}/boot/Image-*
      fi
    fi
}

# Remove the dynamically generated (in kernel.bbclass) post-install script for RPM (generates links that break on FAT)
python write_specfile:prepend:csfsigned() {
    d.setVar('pkg_postinst:kernel-image-image', "")
}

# Add it to the image RPM (the image-image is dynamically created in kernel.bbclass, so we cannot put the file in that one)
FILES:${KERNEL_PACKAGE_NAME}-image:csfsigned += "/boot/os_cntr_signed.bin"

# ====================================================
# 2026-02-25 - Obsoleting old kernel package
#
# Kernel packages writes always the same file
# so we need to make sure that DNF will not
# try to install both old and new package at
# the same time, and will not try to keep
# both of them in the system.
# ====================================================

# The name of the old package you want to obsolete
OLD_PKG_NAME = "kernel-image-5.10.109-hsc-1+ kernel-image-6.12.55-hsc-1+ kernel-image-6.18.65-hsc-1+"

# 1. RREPLACES tells the package manager this package replaces the old one (Maps to RPM 'Obsoletes')
RREPLACES:${KERNEL_PACKAGE_NAME}-image += "${OLD_PKG_NAME}"

# 2. RCONFLICTS prevents both packages from being installed at the same time
RCONFLICTS:${KERNEL_PACKAGE_NAME}-image += "${OLD_PKG_NAME}"

# 3. RPROVIDES ensures anything depending on the old package will be satisfied by this new one
RPROVIDES:${KERNEL_PACKAGE_NAME}-image += "${OLD_PKG_NAME}"
