        LinearLayout logs=card();
        margins(text("▤  SERVER ACCESS LOGS",14,CYAN,true),logs,0);
        logLine(logs,"LIB-1","10.10.5.12","Normal Access",false);
        logLine(logs,"LAB-4","10.10.5.89","⚠ Unauthorized Data Upload (23 GB)",true);
        logLine(logs,"ADM-2","10.10.5.33","Normal Access",false);
        addCard(logs);
        heading("A. IDENTIFY THE HACKED SERVER");
        LinearLayout servers=vertical();
        LinearLayout[] allTiles=new LinearLayout[3];
        serverChoice(servers,"LIB-1","Library resources server",allTiles);
        serverChoice(servers,"LAB-4","Laboratory system server",allTiles);
        serverChoice(servers,"ADM-2","Administrative access server",allTiles);
        for(LinearLayout t:allTiles)if(t!=null && selectedServer.equals(t.getTag()))
            t.setBackground(shape(0xD5265062,GREEN,12));
        margins(servers,column,5);
        heading("B. ARRANGE THE SECURITY RESPONSE");
        info("Long-press and drag each action, or use the ▲ and ▼ arrows to reorder it.");
        LinearLayout holder=vertical();
        margins(holder,column,8);
        showOrderedActions(holder);
        primary("SUBMIT SECURITY PLAN  →",()->{
            boolean correctServer="LAB-4".equals(selectedServer);
            boolean correctSequence=GameRules.responseCorrect(selectedServer, actionOrder, ACTIONS);
            if(correctServer && correctSequence) {award(4);stopSession();go(12);}
            else if(!correctServer) fail("Follow the decrypted clue from Level 3 and look for the unauthorized 23 GB upload.");
            else fail("Respond in a safe sequence: isolate the host, block the hostile IP, scan, then restore from a backup.");
        });
        foot();
    }
    // 12. Confirmation
    private void actionResult() {
        resultHeader("LEVEL 4 CLEARED","All actions correct!","You identified LAB-4 and followed the correct incident-response sequence.",4);
        LinearLayout actions=card();
        for(int i=0;i<ACTIONS.length;i++) {
            margins(text((i+1)+"   ✓   "+localized(ACTIONS[i]),14,GREEN,false),actions,12);
        }
        addCard(actions);
        primary("VIEW MISSION RESULTS  →",()->go(13));
        foot();
    }
    // 13. Save and display results, exactly once per finished run
    private void missionCompleted() {
        stopSession();
        if (!storedResult) {
            lastScoreId=database.insert(player,score,savedElapsed);
            storedResult=true;
            saveSession();
        }
        base("SYSTEM SECURED / CASE CLOSED", "Mission completed!", "You stopped the attacker and protected Lusail University's fictional campus network.",0);
        LinearLayout shield=card();
        TextView icon=text("⬡  ✓",63,GREEN,true);
        icon.setGravity(Gravity.CENTER);
        margins(icon,shield,8);
        TextView message=text("SECURITY RESTORED",19,CYAN,true);
        message.setGravity(Gravity.CENTER);
        margins(message,shield,7);
        addCard(shield);
        LinearLayout stats=card();
        margins(text(localized("INVESTIGATOR")+"   "+player,15,WHITE,true),stats,1);
        margins(text("TOTAL SCORE",12,MUTED,true),stats,18);
        margins(text(score+" / 100",35,GREEN,true),stats,4);
        margins(text("COMPLETION TIME",12,MUTED,true),stats,18);
        margins(text(formatTime(savedElapsed),28,CYAN,true),stats,4);
        margins(text("FOUR LEVELS COMPLETED",12,GREEN,true),stats,17);
        addCard(stats);
        primary("🏆  VIEW LEADERBOARD  →",()->go(14));
        secondary("↻  PLAY AGAIN",()->{stopSession();player="";score=0;highestCompleted=0;
            savedElapsed=0;storedResult=false;lastScoreId=-1;
            screen=1;screenHistory.clear();go(2);});
        foot();
    }
    // 14. Persistent local ranking: score desc, then fastest time
    private void leaderboard() {
        base("CAMPUS INVESTIGATORS", "Leaderboard", "Players rank by highest score. Ties are broken by the shortest completion time.",0);
        LinearLayout banner=card();
        TextView trophy=text("🏆",42,0xFFFFE08A,true);
        trophy.setGravity(Gravity.CENTER);banner.addView(trophy);
        TextView name=text("HALL OF INVESTIGATORS",18,WHITE,true);
        name.setGravity(Gravity.CENTER);
        margins(name,banner,8);
        addCard(banner);
        LinearLayout c=card();
        LinearLayout header=horizontal();
        header.addView(text("#",12,CYAN,true),new LinearLayout.LayoutParams(dp(28),-2));
        header.addView(text("NAME",12,CYAN,true),new LinearLayout.LayoutParams(0,-2,1));
        header.addView(text("SCORE",12,CYAN,true),new LinearLayout.LayoutParams(dp(63),-2));
        header.addView(text("TIME",12,CYAN,true),new LinearLayout.LayoutParams(dp(55),-2));
        c.addView(header);
        List<ScoreDatabase.Entry> entries=database.leaderboard(50);
        if(entries.isEmpty()) {
            margins(text("No completed missions yet. Be the first investigator to secure the campus!",14,MUTED,false),c,23);
        }
        for(int i=0;i<entries.size();i++) {
            ScoreDatabase.Entry entry=entries.get(i);
            boolean mine=entry.id==lastScoreId;
            LinearLayout r=horizontal();
            r.setPadding(dp(5),dp(12),dp(5),dp(12));
            r.setBackground(shape(mine?0xAE493166:0x5515263A,mine?PURPLE:Color.TRANSPARENT,10));
            TextView rank=text(String.valueOf(i+1),13,i==0?0xFFFFD477:WHITE,true);
            r.addView(rank,new LinearLayout.LayoutParams(dp(28),-2));
            TextView nameLabel=text(entry.name,13,mine?PURPLE:WHITE,mine);
            nameLabel.setMaxLines(2);
            r.addView(nameLabel,new LinearLayout.LayoutParams(0,-2,1));
            TextView points=text(String.valueOf(entry.score),13,GREEN,true);
            r.addView(points,new LinearLayout.LayoutParams(dp(63),-2));
            TextView time=text(formatTime(entry.elapsedMs),12,WHITE,false);
            time.setTypeface(Typeface.MONOSPACE);
            r.addView(time,new LinearLayout.LayoutParams(dp(55),-2));
            margins(r,c,7);
        }
        addCard(c);
        primary("⌂  MAIN MENU",()->{stopSession();go(1);});
        if(storedResult) secondary("SEE MY RESULTS",()->go(13));
        foot();
    }

    @Override public void onBackPressed() {
        if (screen == 1) {
            super.onBackPressed();
        } else {
            goBack();
        }
    }
}
