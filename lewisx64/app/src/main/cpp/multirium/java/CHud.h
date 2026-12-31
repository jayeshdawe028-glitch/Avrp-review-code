#ifndef SA_MP_LAUNCHER_CHUD_H
#define SA_MP_LAUNCHER_CHUD_H

#include <jni.h>
#include "game/core/core/Vector2D.h"

class CHud {
public:
    static jobject thiz;
    static bool bIsShow;
    static int iWantedLevel;
    static int iLocalMoney;
    static CVector2D radarBgPos1;
    static CVector2D radarBgPos2;
    static CVector2D radarPos;
    static float radarSize;

    static void toggleAll(bool toggle, bool isChat);
    static void UpdateHudInfo();
    static void UpdateWanted();
    static void UpdateMoney();
    static void UpdateAmmo();
    static void ForceUpdateAmmo();
    static void toggleGps(bool toggle);
    static void toggleLogo(bool toggle);
    static void toggleVoice(bool toggle);
    static void updatePlayerInfo(int id, char *name);
    enum
    {
        BUTTON_MENU,
        BUTTON_QUEST,
        BUTTON_DROP
    };
};

#endif