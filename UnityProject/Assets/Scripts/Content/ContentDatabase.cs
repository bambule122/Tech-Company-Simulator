using System;
using System.Collections.Generic;
using UnityEngine;

namespace MMO.Creator.Content
{
    public enum ContentKind { Item, Race, CharacterClass, Ability, Monster, Npc, Quest, Dungeon, Raid, Building, Resource, Profession, Faction }

    [Serializable]
    public sealed class ContentRecord
    {
        public string id;
        public string displayName;
        public ContentKind kind;
        [TextArea] public string description;
        public int level;
        public int baseValue;
        public bool enabled = true;
    }

    [CreateAssetMenu(menuName = "MMO Creator/Content Database", fileName = "ContentDatabase")]
    public sealed class ContentDatabase : ScriptableObject
    {
        [SerializeField] private List<ContentRecord> records = new List<ContentRecord>();
        public IReadOnlyList<ContentRecord> Records => records;

        public bool TryAdd(ContentRecord record)
        {
            if (record == null || string.IsNullOrWhiteSpace(record.id) || string.IsNullOrWhiteSpace(record.displayName))
                return false;
            if (records.Exists(x => string.Equals(x.id, record.id, StringComparison.OrdinalIgnoreCase)))
                return false;
            record.level = Mathf.Max(1, record.level);
            record.baseValue = Mathf.Max(0, record.baseValue);
            records.Add(record);
            return true;
        }

        public bool TryGet(string id, out ContentRecord record)
        {
            record = records.Find(x => x != null && string.Equals(x.id, id, StringComparison.OrdinalIgnoreCase));
            return record != null;
        }

        public bool TryRemove(string id) => records.RemoveAll(x => x != null && string.Equals(x.id, id, StringComparison.OrdinalIgnoreCase)) > 0;
    }
}