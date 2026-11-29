package cc.chaosemerald.panel.content;

import cc.chaosemerald.panel.data.EventRecord;
import cc.chaosemerald.panel.data.ImageLoader;
import cc.chaosemerald.panel.data.OTWEventRecord;
import cc.chaosemerald.panel.data.PanelRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class EventsPanel extends JPanel {

    public EventsPanel(ImageLoader imageLoader, PanelRecord record, OTWEventRecord botw, OTWEventRecord sotw){
        setLayout(new BorderLayout(7, 7));
        setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel eventPanelList = new JPanel();
        eventPanelList.setLayout(new BoxLayout(eventPanelList, BoxLayout.Y_AXIS));
        eventPanelList.setOpaque(false);

        if(botw != null){
            eventPanelList.add(new OTWSection(imageLoader, botw));
            eventPanelList.add(Box.createVerticalStrut(8));
        }
        if(sotw != null){
            eventPanelList.add(new OTWSection(imageLoader, sotw));
            eventPanelList.add(Box.createVerticalStrut(8));
        }

        for(EventRecord eventRecord : record.getEvents()){
            eventPanelList.add(new EventSection(imageLoader, eventRecord));
            eventPanelList.add(Box.createVerticalStrut(8));
        }

        add(eventPanelList, BorderLayout.NORTH);
    }


}
